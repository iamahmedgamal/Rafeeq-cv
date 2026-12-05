import glob, pymupdf
MM=72/25.4
def ink_margins(pg, dpi=200):
    pm=pg.get_pixmap(dpi=dpi, colorspace=pymupdf.csGRAY)
    w,h,n=pm.width,pm.height,pm.n
    s=pm.samples
    thr=245
    minx,miny,maxx,maxy=w,h,-1,-1
    for y in range(h):
        row=s[y*w:(y+1)*w]
        lo=0
        while lo<w and row[lo]>=thr: lo+=1
        if lo==w: continue
        hi=w-1
        while hi>=0 and row[hi]>=thr: hi-=1
        if y<miny: miny=y
        maxy=y
        if lo<minx: minx=lo
        if hi>maxx: maxx=hi
    if maxx<0: return None
    k=72.0/dpi
    return dict(left=minx*k, right=(w-1-maxx)*k, top=miny*k, bottom=(h-1-maxy)*k, W=pg.rect.width, H=pg.rect.height)
def same_line_collisions(pg):
    words=[w for w in pg.get_text("words") if w[4].strip()]
    from collections import defaultdict
    lines=defaultdict(list)
    for w in words: lines[(w[5],w[6])].append(w)
    out=[]
    for k,ws in lines.items():
        ws.sort(key=lambda w:w[0])
        for i in range(len(ws)-1):
            a,b=ws[i],ws[i+1]
            ox=a[2]-b[0]
            if ox>0.8:
                out.append((a[4],b[4],round(ox,1)))
    return out
files=sorted(glob.glob('/tmp/fs2/*.pdf'))
print(f'{"file":30s} {"L":>5s} {"R":>5s} {"T":>5s} {"B":>5s}  same-line-overlaps')
rows=[]
for f in files:
    d=pymupdf.open(f); pg=d[0]
    m=ink_margins(pg); c=same_line_collisions(pg)
    name=f.split('/')[-1][:-4]
    flag='' if not c else '  <-- '+str(c[:3])
    print(f'{name:30s} {m["left"]/MM:5.1f} {m["right"]/MM:5.1f} {m["top"]/MM:5.1f} {m["bottom"]/MM:5.1f}  {len(c)}{flag}')
