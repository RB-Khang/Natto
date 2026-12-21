#!/usr/bin/env python3
"""Cut an SF2 down to a few presets (and only the instruments + samples they use).

usage: sf2_subset.py IN.sf2 OUT.sf2 BANK:PRESET [BANK:PRESET ...]

Plain SF2 2.x (16-bit samples, sm24 dropped). Keeps generators/modulators as they are,
re-indexes instrument and sample references. Used to make Natto's band.sf2 from
GeneralUser GS (its licence allows modifying the bank and its packaging).
"""
import struct
import sys

GEN_INSTRUMENT = 41
GEN_SAMPLEID = 53


def chunks(data, off, end):
    while off < end:
        cid = data[off:off + 4]
        size = struct.unpack('<I', data[off + 4:off + 8])[0]
        yield cid, off + 8, size
        off += 8 + size + (size & 1)


def read(path):
    data = open(path, 'rb').read()
    assert data[:4] == b'RIFF' and data[8:12] == b'sfbk'
    lists = {}
    for cid, off, size in chunks(data, 12, len(data)):
        if cid == b'LIST':
            kind = data[off:off + 4]
            lists[kind] = {c: data[o:o + s] for c, o, s in chunks(data, off + 4, off + size)}
    return lists


def recs(blob, size):
    return [blob[i:i + size] for i in range(0, len(blob), size)]


def main():
    src, dst, *wanted = sys.argv[1:]
    wanted = [tuple(int(x) for x in w.split(':')) for w in wanted]
    L = read(src)
    info, sdta, p = L[b'INFO'], L[b'sdta'], L[b'pdta']
    smpl = sdta[b'smpl']

    phdr = recs(p[b'phdr'], 38); pbag = recs(p[b'pbag'], 4); pgen = recs(p[b'pgen'], 4)
    pmod = recs(p[b'pmod'], 10)
    inst = recs(p[b'inst'], 22); ibag = recs(p[b'ibag'], 4); igen = recs(p[b'igen'], 4)
    imod = recs(p[b'imod'], 10); shdr = recs(p[b'shdr'], 46)

    def u16(b, o): return struct.unpack('<H', b[o:o + 2])[0]

    # --- presets
    out = {k: [] for k in ('phdr', 'pbag', 'pgen', 'pmod', 'inst', 'ibag', 'igen', 'imod', 'shdr')}
    inst_map, samp_map = {}, {}
    kept_presets = []
    for i in range(len(phdr) - 1):
        bank, preset = u16(phdr[i], 22), u16(phdr[i], 20)
        if (bank, preset) in wanted:
            kept_presets.append(i)
    missing = set(wanted) - {(u16(phdr[i], 22), u16(phdr[i], 20)) for i in kept_presets}
    assert not missing, f'missing presets {missing}'

    # pass 1: find instruments used
    for i in kept_presets:
        for b in range(u16(phdr[i], 24), u16(phdr[i + 1], 24)):
            for g in range(u16(pbag[b], 0), u16(pbag[b + 1], 0)):
                if u16(pgen[g], 0) == GEN_INSTRUMENT:
                    inst_map.setdefault(u16(pgen[g], 2), len(inst_map))
    # samples used by those instruments (+ stereo links)
    for old in sorted(inst_map, key=inst_map.get):
        for b in range(u16(inst[old], 20), u16(inst[old + 1], 20)):
            for g in range(u16(ibag[b], 0), u16(ibag[b + 1], 0)):
                if u16(igen[g], 0) == GEN_SAMPLEID:
                    samp_map.setdefault(u16(igen[g], 2), len(samp_map))
    changed = True
    while changed:
        changed = False
        for s in list(samp_map):
            link, stype = u16(shdr[s], 42), u16(shdr[s], 44)
            if stype in (2, 4) and link not in samp_map:
                samp_map[link] = len(samp_map); changed = True

    # write presets
    for i in kept_presets:
        h = bytearray(phdr[i]); struct.pack_into('<H', h, 24, len(out['pbag'])); out['phdr'].append(bytes(h))
        for b in range(u16(phdr[i], 24), u16(phdr[i + 1], 24)):
            out['pbag'].append(struct.pack('<HH', len(out['pgen']), len(out['pmod'])))
            for g in range(u16(pbag[b], 0), u16(pbag[b + 1], 0)):
                r = bytearray(pgen[g])
                if u16(r, 0) == GEN_INSTRUMENT:
                    struct.pack_into('<H', r, 2, inst_map[u16(r, 2)])
                out['pgen'].append(bytes(r))
            out['pmod'].extend(pmod[u16(pbag[b], 2):u16(pbag[b + 1], 2)])
    out['phdr'].append(b'EOP'.ljust(20, b'\0') + struct.pack('<HHHIII', 0, 0, len(out['pbag']), 0, 0, 0))
    out['pbag'].append(struct.pack('<HH', len(out['pgen']), len(out['pmod'])))
    out['pgen'].append(b'\0' * 4); out['pmod'].append(b'\0' * 10)

    # write instruments
    for old in sorted(inst_map, key=inst_map.get):
        h = bytearray(inst[old]); struct.pack_into('<H', h, 20, len(out['ibag'])); out['inst'].append(bytes(h))
        for b in range(u16(inst[old], 20), u16(inst[old + 1], 20)):
            out['ibag'].append(struct.pack('<HH', len(out['igen']), len(out['imod'])))
            for g in range(u16(ibag[b], 0), u16(ibag[b + 1], 0)):
                r = bytearray(igen[g])
                if u16(r, 0) == GEN_SAMPLEID:
                    struct.pack_into('<H', r, 2, samp_map[u16(r, 2)])
                out['igen'].append(bytes(r))
            out['imod'].extend(imod[u16(ibag[b], 2):u16(ibag[b + 1], 2)])
    out['inst'].append(b'EOI'.ljust(20, b'\0') + struct.pack('<H', len(out['ibag'])))
    out['ibag'].append(struct.pack('<HH', len(out['igen']), len(out['imod'])))
    out['igen'].append(b'\0' * 4); out['imod'].append(b'\0' * 10)

    # samples: copy each one's data + 46 zero points
    new_smpl = bytearray()
    for old in sorted(samp_map, key=samp_map.get):
        r = shdr[old]
        name = r[:20]
        start, end, ls, le, rate = struct.unpack('<IIIII', r[20:40])
        pitch, corr = r[40], r[41]
        link, stype = u16(r, 42), u16(r, 44)
        base = len(new_smpl) // 2
        new_smpl += smpl[start * 2:end * 2] + b'\0' * 92
        nlink = samp_map.get(link, 0) if stype in (2, 4) else 0
        out['shdr'].append(name + struct.pack('<IIIII', base, base + end - start, base + ls - start,
                                              base + le - start, rate)
                           + bytes([pitch, corr]) + struct.pack('<HH', nlink, stype))
    out['shdr'].append(b'EOS'.ljust(20, b'\0') + b'\0' * 26)

    def chunk(cid, body):
        return cid + struct.pack('<I', len(body)) + body + (b'\0' if len(body) & 1 else b'')

    def lst(kind, items):
        body = kind + b''.join(chunk(c, b) for c, b in items)
        return chunk(b'LIST', body)

    info_items = [(c, b) for c, b in info.items()]
    info_items.append((b'ICMT', b'Subset of GeneralUser GS v2.0.3 for Natto (presets ' +
                       ' '.join(f'{b}:{p}' for b, p in wanted).encode() + b').\0\0'))
    pdta = [(b'p' + k[1:].encode() if False else k.encode(), b''.join(v)) for k, v in out.items()]
    body = b'sfbk' + lst(b'INFO', info_items) + lst(b'sdta', [(b'smpl', bytes(new_smpl))]) + lst(b'pdta', pdta)
    open(dst, 'wb').write(b'RIFF' + struct.pack('<I', len(body)) + body)
    print(f'{dst}: {len(kept_presets)} presets, {len(inst_map)} instruments, {len(samp_map)} samples, '
          f'{(len(body) + 8) / 1e6:.1f} MB')


if __name__ == '__main__':
    main()
