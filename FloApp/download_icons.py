import urllib.request
import re
import os
import ssl

icons = {
    "ic_corn": "https://raw.githubusercontent.com/google/material-design-icons/master/symbols/web/corn/materialsymbolsoutlined/corn_24dp_fill1_wght400_GRAD0_opsz24.svg",
    "ic_rice": "https://raw.githubusercontent.com/google/material-design-icons/master/symbols/web/grass/materialsymbolssharp/grass_24dp_fill1_wght400_GRAD0_opsz24.svg",
    "ic_vegetable": "https://raw.githubusercontent.com/google/material-design-icons/master/symbols/web/nutrition/materialsymbolsoutlined/nutrition_24dp_fill1_wght400_GRAD0_opsz24.svg",
    "ic_sugarcane": "https://raw.githubusercontent.com/google/material-design-icons/master/symbols/web/spa/materialsymbolsoutlined/spa_24dp_fill1_wght400_GRAD0_opsz24.svg",
    "ic_cassava": "https://raw.githubusercontent.com/google/material-design-icons/master/symbols/web/energy_savings_leaf/materialsymbolsoutlined/energy_savings_leaf_24dp_fill1_wght400_GRAD0_opsz24.svg",
    "ic_fruit": "https://raw.githubusercontent.com/google/material-design-icons/master/symbols/web/apple/materialsymbolsoutlined/apple_24dp_fill1_wght400_GRAD0_opsz24.svg"
}

out_dir = "/Users/drewbasadre/Computer Science Stuff/Side Projects/Agri.ph-Final-/FloApp/app/src/main/res/drawable"
os.makedirs(out_dir, exist_ok=True)

ctx = ssl.create_default_context()
ctx.check_hostname = False
ctx.verify_mode = ssl.CERT_NONE

for name, url in icons.items():
    try:
        req = urllib.request.Request(url, headers={'User-Agent': 'Mozilla/5.0'})
        with urllib.request.urlopen(req, context=ctx) as response:
            svg = response.read().decode('utf-8')
            paths = re.findall(r'd="([^"]+)"', svg)
            if paths:
                xml = f'''<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24"
    android:tint="?attr/colorControlNormal">'''
                for p in paths:
                    xml += f'''\n    <path android:fillColor="@android:color/white" android:pathData="{p}"/>'''
                xml += "\n</vector>"
                
                with open(os.path.join(out_dir, f"{name}.xml"), "w") as f:
                    f.write(xml)
                print(f"Downloaded {name} successfully.")
            else:
                print(f"Failed to find path for {name}")
    except Exception as e:
        print(f"Error on {name}: {e}")
