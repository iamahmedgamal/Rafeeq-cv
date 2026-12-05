# Photo fixture for photogate

`photo-fixture-600x800.png` is the default image `web/photogate.mjs` should use, so the gate runs
green from a clean checkout without any environment variable.

## What it is

A synthetic head-and-shoulders portrait, 600x800 px (3:4), PNG, about 30 KB. It is drawn from
geometric shapes, not photographed, and it does not depict a real person. There is no model release
to obtain and no likeness to clear, which is the reason it is synthetic rather than a stock portrait:
a face in a test fixture is somebody's face if it is a real one.

## Provenance and licence

Generated for this project with Pillow (PIL) from the shapes in the generator recorded below. It
carries no third-party rights and may be redistributed with the repository under the repository's own
licence.

Generator, for regeneration or for a variant at another size:

    python3 - <<'PY'
    from PIL import Image, ImageDraw, ImageFilter
    W, H = 600, 800
    img = Image.new('RGB', (W, H)); d = ImageDraw.Draw(img)
    for y in range(H):
        t = y / H; d.line([(0, y), (W, y)], fill=(int(233 - 20 * t), int(236 - 18 * t), int(241 - 16 * t)))
    d.ellipse([-170, 555, W + 170, 1190], fill=(56, 66, 84))
    d.rounded_rectangle([262, 455, 338, 585], radius=38, fill=(198, 152, 122))
    d.ellipse([258, 540, 342, 600], fill=(180, 134, 106))
    d.ellipse([190, 120, 410, 320], fill=(46, 40, 38))
    d.ellipse([196, 165, 404, 515], fill=(214, 168, 134))
    d.ellipse([178, 300, 212, 356], fill=(204, 158, 126))
    d.ellipse([388, 300, 422, 356], fill=(204, 158, 126))
    d.chord([190, 120, 410, 340], 180, 360, fill=(46, 40, 38))
    d.ellipse([190, 120, 410, 262], fill=(46, 40, 38))
    shade = Image.new('L', (W, H), 0); sd = ImageDraw.Draw(shade)
    sd.ellipse([300, 240, 440, 520], fill=60)
    img = Image.composite(Image.new('RGB', (W, H), (197, 150, 118)), img, shade.filter(ImageFilter.GaussianBlur(45)))
    d = ImageDraw.Draw(img)
    d.ellipse([246, 318, 284, 338], fill=(250, 250, 250)); d.ellipse([316, 318, 354, 338], fill=(250, 250, 250))
    d.ellipse([258, 321, 276, 335], fill=(46, 38, 34)); d.ellipse([324, 321, 342, 335], fill=(46, 38, 34))
    d.line([(240, 300), (288, 296)], fill=(64, 52, 46), width=7); d.line([(312, 296), (360, 300)], fill=(64, 52, 46), width=7)
    d.line([(300, 344), (295, 402), (309, 406)], fill=(184, 138, 108), width=6)
    d.arc([266, 424, 334, 466], 15, 165, fill=(148, 94, 84), width=7)
    img = img.filter(ImageFilter.GaussianBlur(1.0)); img.save('photo.png', optimize=True)
    PY

## How to install

    cp photo-fixture-600x800.png <engine tree>/web/fixtures/photo.png

and apply `photogate-fixture.patch` to `web/photogate.mjs`: it defaults `PHOTO` to
`web/fixtures/photo.png` beside the module and keeps the environment override, so a real photo can
still be substituted.

## What it does not replace

A synthetic portrait exercises the geometry: a 3:4 head shot, 22 mm slot, one page, name first. It
says nothing about how a real photograph's tone or background looks inside a colour layout. Keep
running the gate with a real photo through `PHOTO=` when judging appearance; this fixture only
guarantees the gate can run at all.
