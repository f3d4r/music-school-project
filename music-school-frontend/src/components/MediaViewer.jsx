/**
 * Компонент для превью медиафайлов по расширению.
 * - картинки: <img>
 * - аудио: <audio controls>
 * - видео: <video controls>
 * - остальное: иконка + название (без скачивания)
 */

const IMAGE_EXT = ['jpg', 'jpeg', 'png', 'gif', 'webp', 'svg'];
const AUDIO_EXT = ['mp3', 'wav', 'ogg', 'm4a', 'aac'];
const VIDEO_EXT = ['mp4', 'webm', 'mov', 'mkv'];

export function getFileType(filePath) {
  if (!filePath) return 'other';
  const ext = filePath.split('.').pop().toLowerCase();
  if (IMAGE_EXT.includes(ext)) return 'image';
  if (AUDIO_EXT.includes(ext)) return 'audio';
  if (VIDEO_EXT.includes(ext)) return 'video';
  return 'other';
}

export default function MediaViewer({ filePath, fileName }) {
  if (!filePath) return null;

  const url = `http://localhost:8080${filePath}`;
  const type = getFileType(filePath);
  const displayName = fileName || filePath.split('/').pop();

  if (type === 'image') {
    return (
      <div className="media-viewer">
        <img src={url} alt={displayName} className="media-image" />
      </div>
    );
  }

  if (type === 'audio') {
    return (
      <div className="media-viewer">
        <audio src={url} controls preload="metadata" className="media-audio" />
      </div>
    );
  }

  if (type === 'video') {
    return (
      <div className="media-viewer">
        <video src={url} controls preload="metadata" className="media-video" />
      </div>
    );
  }

  // прочие файлы — просто значок и название, без скачивания
  return (
    <div style={{ padding: '8px 12px', background: 'var(--background)', borderRadius: 'var(--radius)', color: 'var(--text-muted)', fontSize: '13px' }}>
      📎 {displayName}
    </div>
  );
}
