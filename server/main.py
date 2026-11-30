from fastapi import FastAPI, HTTPException
from pydantic import BaseModel
import yt_dlp
import uvicorn

app = FastAPI(title="Gillco Systems Media Extractor")

class URLRequest(BaseModel):
    url: str

@app.post("/extract")
async def extract_media(request: URLRequest):
    ydl_opts = {'quiet': True, 'no_warnings': True, 'format': 'bestaudio/best'}
    try:
        with yt_dlp.YoutubeDL(ydl_opts) as ydl:
            info = ydl.extract_info(request.url, download=False)
            if 'entries' in info:
                tracks = []
                for entry in info['entries']:
                    if entry:
                        track_info = ydl.extract_info(entry.get('url'), download=False)
                        tracks.append({"id": entry.get('id'), "title": entry.get('title', 'Unknown'), "url": track_info.get('url')})
                return {"type": "mix", "title": info.get('title', 'Mix'), "tracks": tracks}
            else:
                return {"type": "single", "title": info.get('title', 'Track'), "tracks": [{"id": info.get('id'), "title": info.get('title'), "url": info.get('url')}]}
    except Exception as e:
        raise HTTPException(status_code=400, detail=str(e))

if __name__ == "__main__":
    uvicorn.run(app, host="0.0.0.0", port=8000)
