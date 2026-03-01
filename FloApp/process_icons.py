from PIL import Image
import os

images = {
    "ic_vegetable.png": "media__1772346336067.png",
    "ic_sugarcane.png": "media__1772346336069.png",
    "ic_fruit.png": "media__1772346336072.png",
    "ic_corn.png": "media__1772346336146.png"
}

out_dir = "app/src/main/res/drawable-nodpi"
src_dir = "/Users/drewbasadre/.gemini/antigravity/brain/b34fe739-9b09-4151-9114-95e553500c75"

for out_name, in_name in images.items():
    file_path = os.path.join(src_dir, in_name)
    out_path = os.path.join(out_dir, out_name)
    try:
        img = Image.open(file_path).convert("RGBA")
        img = img.resize((256, 256), Image.Resampling.LANCZOS)
        datas = img.getdata()
        newData = []
        for item in datas:
            if item[0] > 220 and item[1] > 220 and item[2] > 220:
                newData.append((255, 255, 255, 0))
            else:
                newData.append(item)
        img.putdata(newData)
        img.save(out_path, "PNG")
        print(f"Processed {out_name}")
    except Exception as e:
        print(f"Error for {out_name}: {e}")
