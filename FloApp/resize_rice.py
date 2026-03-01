from PIL import Image
import os

src_img = "/Users/drewbasadre/.gemini/antigravity/brain/b34fe739-9b09-4151-9114-95e553500c75/media__1772345915296.png"
out_img = "app/src/main/res/drawable-nodpi/ic_rice.png"

def process_rice():
    try:
        if not os.path.exists(src_img):
            print("Source image not found.")
            return

        img = Image.open(src_img).convert("RGBA")
        
        # Make white transparent
        datas = img.getdata()
        newData = []
        for item in datas:
            if item[0] > 220 and item[1] > 220 and item[2] > 220:
                newData.append((255, 255, 255, 0))
            else:
                newData.append(item)
        img.putdata(newData)

        # Crop to the actual drawing's bounding box to remove excess whitespace
        bbox = img.getbbox()
        if bbox:
            img = img.crop(bbox)
        
        # Calculate new size maintaining aspect ratio
        target_size = 256
        ratio = min(target_size / img.width, target_size / img.height)
        new_width = int(img.width * ratio)
        new_height = int(img.height * ratio)
        
        img = img.resize((new_width, int(new_height)), Image.Resampling.LANCZOS)
        
        # Create a new square 256x256 transparent canvas and paste the centered image
        new_img = Image.new("RGBA", (target_size, target_size), (255, 255, 255, 0))
        offset_x = (target_size - new_width) // 2
        offset_y = (target_size - new_height) // 2
        new_img.paste(img, (offset_x, offset_y), img)
        
        new_img.save(out_img, "PNG")
        print(f"Successfully processed and scaled rice icon to {target_size}x{target_size}.")

    except Exception as e:
        print(f"Error: {e}")

process_rice()
