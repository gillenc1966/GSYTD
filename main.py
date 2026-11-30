from flask import Flask, request, jsonify
import yt_dlp

app = Flask(__name__)

@app.route('/extract', methods=['POST'])
def extract_media():
    # Get the JSON data sent from the Android app
    data = request.get_json()
    target_url = data.get('url')
    
    # yt-dlp configuration
    ydl_opts = {'quiet': True, 'no_warnings': True, 'format': 'bestaudio/best'}
    
    try:
        with yt_dlp.YoutubeDL(ydl_opts) as ydl:
            info = ydl.extract_info(target_url, download=False)
            
            # Check if it's a playlist/mix or a single track
            if 'entries' in info:
                tracks = []
                for entry in info['entries']:
                    if entry:
                        track_info = ydl.extract_info(entry.get('url'), download=False)
                        tracks.append({
                            "id": entry.get('id'), 
                            "title": entry.get('title', 'Unknown'), 
                            "url": track_info.get('url')
                        })
                return jsonify({"type": "mix", "title": info.get('title', 'Mix'), "tracks": tracks})
            else:
                return jsonify({
                    "type": "single", 
                    "title": info.get('title', 'Track'), 
                    "tracks": [{"id": info.get('id'), "title": info.get('title'), "url": info.get('url')}]
                })
    except Exception as e:
        return jsonify({"error": str(e)}), 400

if __name__ == '__main__':
    # 0.0.0.0 allows the Android app to connect to this server
    app.run(host='0.0.0.0', port=8000)
