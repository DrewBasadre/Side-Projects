from PIL import Image
import os

src_dir = "/Users/drewbasadre/.gemini/antigravity/brain/b34fe739-9b09-4151-9114-95e553500c75"
res_dir = "app/src/main/res/drawable-nodpi"
xml_dir = "app/src/main/res/drawable"

def process_and_save(img, out_name):
    img = img.convert("RGBA")
    datas = img.getdata()
    newData = []
    for item in datas:
        if item[0] > 220 and item[1] > 220 and item[2] > 220:
            newData.append((255, 255, 255, 0)) # transparent background
        else:
            newData.append(item)
    img.putdata(newData)
    img.save(os.path.join(res_dir, out_name), "PNG")

# 1. Expand Rice to 100x100
rice_path = os.path.join(res_dir, "ic_rice.png")
if os.path.exists(rice_path):
    img_rice = Image.open(rice_path)
    img_rice = img_rice.resize((100, 100), Image.Resampling.LANCZOS)
    process_and_save(img_rice, "ic_rice.png")
    print("Resized ic_rice.png to 100x100")

# 2. current vegetable -> cassava
old_veg_path = os.path.join(res_dir, "ic_vegetable.png")
if os.path.exists(old_veg_path):
    img_cassava = Image.open(old_veg_path)
    process_and_save(img_cassava, "ic_cassava.png")
    print("Moved current ic_vegetable.png to ic_cassava.png")
    
    # remove old xml if it somehow still exists
    try:
        os.remove(os.path.join(xml_dir, "ic_cassava.xml"))
    except:
        pass

# 3. Use newly uploaded image as vegetable
new_veg_img = "media__1772346630813.png" 
new_veg_path = os.path.join(src_dir, new_veg_img)
if os.path.exists(new_veg_path):
    img_new_veg = Image.open(new_veg_path)
    img_new_veg = img_new_veg.resize((256, 256), Image.Resampling.LANCZOS)
    process_and_save(img_new_veg, "ic_vegetable.png")
    print("Processed new ic_vegetable.png")

