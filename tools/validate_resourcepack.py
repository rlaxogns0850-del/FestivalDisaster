#!/usr/bin/env python3
"""Static validator for the FestivalDisaster 1.21.1 resource pack."""
from __future__ import annotations
import hashlib
import json
import os
import re
import sys
import zipfile

PACK = sys.argv[1] if len(sys.argv) > 1 else "resourcepack/FestivalDisaster-UI-ResourcePack-1.21.1-v0.7.9.zip"

with zipfile.ZipFile(PACK) as zf:
    bad_member = zf.testzip()
    assert bad_member is None, f"Corrupt zip member: {bad_member}"
    names = set(zf.namelist())
    files = {n: zf.read(n) for n in names if not n.endswith('/')}

meta = json.loads(files['pack.mcmeta'])
assert meta['pack']['pack_format'] == 34, meta
assert '1.21.1' in meta['pack']['description']

json_files = [n for n in files if n.endswith('.json')]
parsed = {}
for name in json_files:
    parsed[name] = json.loads(files[name])

# Validate all custom item-model references and all referenced textures.
model_files = set()
texture_files = set()
for name in files:
    if not name.startswith('assets/'):
        continue
    parts = name.split('/')
    if len(parts) >= 5 and parts[2] == 'models' and name.endswith('.json'):
        model_files.add(parts[1] + ':' + '/'.join(parts[3:]).removesuffix('.json'))
    if len(parts) >= 5 and parts[2] == 'textures' and name.endswith('.png'):
        texture_files.add(parts[1] + ':' + '/'.join(parts[3:]).removesuffix('.png'))
missing_models = []
missing_textures = []
legacy_predicates = []
unsorted = []
for name, obj in parsed.items():
    if not name.startswith('assets/minecraft/models/item/'):
        continue
    for ov in obj.get('overrides', []):
        pred = ov.get('predicate', {})
        if 'custom_model_data' in pred:
            val = pred['custom_model_data']
            if not isinstance(val, (int, float)):
                legacy_predicates.append((name, val))
        model = ov.get('model')
        if model and model.startswith('festivaldisaster:') and model not in model_files:
            missing_models.append((name, model))
    overrides = obj.get('overrides', [])
    cmds = [o.get('predicate', {}).get('custom_model_data') for o in overrides]
    if cmds and all(isinstance(v, (int, float)) for v in cmds) and cmds != sorted(cmds):
        unsorted.append(name)
    textures = obj.get('textures', {})
    for key, value in textures.items():
        if not isinstance(value, str) or ':' not in value:
            continue
        asset = value
        if asset.startswith('festivaldisaster:') and asset not in texture_files:
            missing_textures.append((name, key, value))

# Validate resource-pack sounds.json entries against actual audio files.
sound_jsons = [n for n in files if n.endswith('/sounds.json')]
missing_sounds = []
for name in sound_jsons:
    sounds = json.loads(files[name])
    base = name.removesuffix('sounds.json')
    for event, value in sounds.items():
        for entry in value.get('sounds', []):
            sound = entry.get('name') if isinstance(entry, dict) else entry
            if not sound:
                continue
            if ':' in sound:
                namespace, sound_path = sound.split(':', 1)
            else:
                namespace, sound_path = name.split('/')[1], sound
            path = f"assets/{namespace}/sounds/{sound_path}.ogg"
            if path not in names:
                missing_sounds.append((event, path))

assert not legacy_predicates, f"Non-numeric 1.21.1 custom_model_data: {legacy_predicates}"
assert not unsorted, f"Unsorted custom_model_data overrides: {unsorted}"
assert not missing_models, f"Missing referenced models: {missing_models}"
assert not missing_textures, f"Missing referenced textures: {missing_textures}"
assert not missing_sounds, f"Missing sound files: {missing_sounds}"

print(f"PASS: zip integrity, {len(json_files)} JSON files, pack_format=34")
print(f"PASS: all custom_model_data predicates numeric and sorted")
print(f"PASS: all model/texture/sound references resolve")
print(f"Files: {len(files)}; bytes: {sum(map(len, files.values()))}")
print("SHA-256:", hashlib.sha256(open(PACK, 'rb').read()).hexdigest())
