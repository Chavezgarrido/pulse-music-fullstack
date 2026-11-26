const ITUNES_BASE_URL = 'https://itunes.apple.com/search';

export function formatSeconds(seconds) {
  if (!seconds || isNaN(seconds)) return '0:00';
  const mins = Math.floor(seconds / 60);
  const secs = Math.floor(seconds % 60);
  return `${mins}:${secs < 10 ? '0' : ''}${secs}`;
}

export function mapItunesTrack(item) {
  const artwork = item.artworkUrl100 || '';
  const duracionSegundos = item.trackTimeMillis
    ? Math.round(item.trackTimeMillis / 1000)
    : 210;

  return {
    id: item.trackId,
    titulo: item.trackName || 'Sin título',
    artista: item.artistName || 'Artista desconocido',
    album: item.collectionName || 'Álbum desconocido',
    caratulaMini: artwork,
    caratula: artwork ? artwork.replace('100x100bb', '600x600bb') : '',
    audio: item.previewUrl || '',
    duracionRealSegundos: duracionSegundos,
    duracion: formatSeconds(duracionSegundos),
    genero: item.primaryGenreName || 'Música',
    fechaLanzamiento: item.releaseDate ? item.releaseDate.slice(0, 10) : '',
  };
}

export async function searchItunes(term, limit = 20) {
  if (!term || !term.trim()) return [];
  const url = `${ITUNES_BASE_URL}?term=${encodeURIComponent(term)}&media=music&entity=song&limit=${limit}`;
  const response = await fetch(url);
  if (!response.ok) {
    throw new Error('Error al consultar el catálogo de iTunes');
  }
  const data = await response.json();
  return (data.results || [])
    .filter((item) => item.previewUrl)
    .map(mapItunesTrack);
}

export async function searchSongsByArtist(artistName, limit = 25) {
  if (!artistName || !artistName.trim()) return [];
  const url = `${ITUNES_BASE_URL}?term=${encodeURIComponent(artistName)}&media=music&entity=song&attribute=artistTerm&limit=${limit}`;
  const response = await fetch(url);
  if (!response.ok) {
    throw new Error('Error al obtener canciones del artista');
  }
  const data = await response.json();
  return (data.results || [])
    .filter((item) => item.previewUrl)
    .map(mapItunesTrack);
}

export async function searchAlbumsByArtist(artistName, limit = 15) {
  if (!artistName || !artistName.trim()) return [];
  const url = `${ITUNES_BASE_URL}?term=${encodeURIComponent(artistName)}&media=music&entity=album&attribute=artistTerm&limit=${limit}`;
  const response = await fetch(url);
  if (!response.ok) {
    throw new Error('Error al obtener álbumes del artista');
  }
  const data = await response.json();
  return (data.results || []).map((album) => {
    const artwork = album.artworkUrl100 || '';
    return {
      id: album.collectionId,
      titulo: album.collectionName || 'Álbum',
      artista: album.artistName || 'Artista desconocido',
      caratulaMini: artwork,
      caratula: artwork ? artwork.replace('100x100bb', '600x600bb') : '',
      anio: album.releaseDate ? album.releaseDate.slice(0, 4) : '',
      trackCount: album.trackCount || 0,
    };
  });
}

export async function searchPodcasts(term = 'tecnologia', limit = 20) {
  if (!term || !term.trim()) return [];
  const url = `${ITUNES_BASE_URL}?term=${encodeURIComponent(term)}&media=podcast&entity=podcast&limit=${limit}`;
  const response = await fetch(url);
  if (!response.ok) {
    throw new Error('Error al obtener podcasts');
  }
  const data = await response.json();
  return (data.results || []).map((pod) => {
    const artwork = pod.artworkUrl600 || pod.artworkUrl100 || '';
    return {
      id: pod.collectionId || pod.trackId,
      titulo: pod.collectionName || pod.trackName || 'Podcast',
      artista: pod.artistName || 'Creador desconocido',
      caratulaMini: pod.artworkUrl100 || artwork,
      caratula: artwork,
      genero: pod.primaryGenreName || 'Podcast',
      episodios: pod.trackCount || 0,
      feedUrl: pod.feedUrl || '',
    };
  });
}

export async function searchGlobalData(term) {
  if (!term || !term.trim()) {
    return { canciones: [], artistas: [], albumes: [] };
  }

  const encoded = encodeURIComponent(term);
  const [songsRes, albumsRes] = await Promise.all([
    fetch(`${ITUNES_BASE_URL}?term=${encoded}&media=music&entity=song&limit=25`),
    fetch(`${ITUNES_BASE_URL}?term=${encoded}&media=music&entity=album&limit=12`),
  ]);

  const [songsData, albumsData] = await Promise.all([
    songsRes.ok ? songsRes.json() : { results: [] },
    albumsRes.ok ? albumsRes.json() : { results: [] },
  ]);

  const canciones = (songsData.results || [])
    .filter((item) => item.previewUrl)
    .map(mapItunesTrack);

  // Construimos los artistas únicos tomando la carátula de su canción/álbum como foto
  const artistasMap = new Map();
  canciones.forEach((track) => {
    if (track.artista && !artistasMap.has(track.artista)) {
      artistasMap.set(track.artista, {
        nombre: track.artista,
        foto: track.caratula || track.caratulaMini || 'https://placehold.co/200x200/1d122e/ffffff?text=Artista',
        genero: track.genero || 'Música',
      });
    }
  });
  const artistas = Array.from(artistasMap.values()).slice(0, 8);

  const albumesMap = new Map();
  (albumsData.results || []).forEach((album) => {
    const titulo = album.collectionName || 'Álbum';
    if (!albumesMap.has(titulo)) {
      const artwork = album.artworkUrl100 || '';
      albumesMap.set(titulo, {
        id: album.collectionId,
        titulo,
        artista: album.artistName || 'Artista desconocido',
        caratulaMini: artwork,
        caratula: artwork ? artwork.replace('100x100bb', '600x600bb') : '',
        anio: album.releaseDate ? album.releaseDate.slice(0, 4) : '',
      });
    }
  });
  const albumes = Array.from(albumesMap.values()).slice(0, 8);

  return { canciones, artistas, albumes };
}