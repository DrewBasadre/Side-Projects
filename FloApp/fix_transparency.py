from PIL import Image
import os

def make_transparent(file_path):
    try:
        img = Image.open(file_path)
        img = img.convert("RGBA")
        datas = img.getdata()

        newData = []
        for item in datas:
            # Change all white (also shades of whites)
            if item[0] > 220 and item[1] > 220 and item[2] > 220:
                newData.append((255, 255, 255, 0)) # Transparent
            else:
                newData.append(item)

        img.putdata(newData)
        img.save(file_path, "PNG")
        print(f"Fixed {file_path}")
    except Exception as e:
        print(f"Error for {file_path}: {e}")

make_transparent("app/src/main/res/drawable-nodpi/ic_corn.png")
make_transparent("app/src/main/res/drawable-nodpi/ic_rice.png")
