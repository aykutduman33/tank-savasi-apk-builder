# Kullanim: blender -b -P tools/blender_optimize.py -- giris.glb cikis.glb 0.4 1024
# (0.4 = kalacak ucgen orani, 1024 = en buyuk doku boyutu)
import bpy, sys
src, dst, ratio, size = sys.argv[sys.argv.index("--") + 1:]
ratio, size = float(ratio), int(size)
bpy.ops.wm.read_factory_settings(use_empty=True)
bpy.ops.import_scene.gltf(filepath=src)
for o in bpy.context.scene.objects:
    if o.type != "MESH" or len(o.data.polygons) < 200:
        continue
    if o.data.users > 1:
        o.data = o.data.copy()
    bpy.context.view_layer.objects.active = o
    m = o.modifiers.new("dec", "DECIMATE")
    m.ratio = ratio
    bpy.ops.object.modifier_apply(modifier=m.name)
for img in bpy.data.images:
    w, h = img.size
    if max(w, h) > size:
        k = size / max(w, h)
        img.scale(max(1, int(w * k)), max(1, int(h * k)))
        img.pack()
# Nesneler birlestirilmez: track_, wheel_, turret_, gun_ adlari korunur
bpy.ops.export_scene.gltf(filepath=dst, export_format="GLB")
