#!/usr/bin/env python3
"""Capture actual screens using fixture data on the isolated emulator only."""
import pathlib
import re
import sys
import time
import urllib.request
from device_smoke import adb, root_app, screen, shot, swipe, tap

ROOT = pathlib.Path('docs/wear-v2')

def focus(text):
    for _ in range(12):
        for node in screen().iter('node'):
            if node.get('text') == text:
                b=list(map(int,re.findall(r'\d+',node.get('bounds',''))))
                if len(b)==4 and b[1]>=80 and b[3]<=390: return
        swipe('up')
    raise RuntimeError('Could not frame '+text)


def online():
    root_app(); shot(ROOT/'home-top.png'); swipe('up'); shot(ROOT/'home-playlists.png')
    focus('Solar Drift'); shot(ROOT/'home-singles.png')
    tap('Opciones de Ocean Drive'); focus('Descargar canción'); shot(ROOT/'song-menu.png')
    root_app(); tap('Library'); shot(ROOT/'library.png'); tap('Canciones'); focus('Solar Drift'); shot(ROOT/'library-songs.png')
    root_app(); tap('Downloads'); shot(ROOT/'downloads-top.png'); focus('Solar Drift'); shot(ROOT/'downloads.png')
    root_app(); tap('Search')
    for _ in range(4):
        editor=next((n for n in screen().iter('node') if n.get('class')=='android.widget.EditText'),None)
        if editor is not None:
            b=list(map(int,re.findall(r'\d+',editor.get('bounds'))))
            if 60 < (b[1]+b[3])/2 < 380:
                adb('shell','input','tap',str((b[0]+b[2])//2),str((b[1]+b[3])//2)); time.sleep(3); break
        swipe('up')
    else: raise RuntimeError('Search editor not visible')
    # Touch input reproduces Wear Gboard's input connection; adb "input text" edits its extracted editor only.
    for x,y in [(331,342),(342,204),(233,274),(277,274),(213,204)]:
        adb('shell','input','tap',str(x),str(y));time.sleep(.25)
    adb('shell','input','tap','388','136');time.sleep(3)
    focus('Night Drive'); shot(ROOT/'search.png')


def offline():
    urllib.request.urlopen('http://127.0.0.1:8765/__test__/offline').read()
    root_app();shot(ROOT/'home-offline.png')
    tap('Library');tap('Canciones');focus('Solar Drift');shot(ROOT/'library-offline.png')
    tap('Solar Drift');time.sleep(3)
    adb('shell','input','keyevent','90');time.sleep(2)
    shot(ROOT/'player.png')
    adb('shell','screenrecord','--time-limit','8','--bit-rate','1000000','/data/local/tmp/downtify-v2-player.mp4')
    (ROOT/'player-animation.mp4').write_bytes(adb('exec-out','cat','/data/local/tmp/downtify-v2-player.mp4'))
    tap('Volumen');tap('Subir volumen');shot(ROOT/'volume.png');tap('Bajar volumen')
    adb('shell','input','keyevent','4');time.sleep(.6)
    tap('Opciones del reproductor');shot(ROOT/'player-options.png')
    adb('shell','input','keyevent','4');time.sleep(.6)
    tap('Cola de reproducción');shot(ROOT/'queue.png')
    (ROOT/'offline-media-session.txt').write_bytes(adb('shell','dumpsys','media_session'))
    print('Offline media evidence saved',flush=True)


if __name__=='__main__':
    {'online':online,'offline':offline}[sys.argv[1]]()
