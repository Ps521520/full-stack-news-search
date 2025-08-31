const API_BASE_URL = import.meta.env.VITE_NEWS_SEARCH_API_BASE_URL;
export async function getNews({q, page, offline}) {
    const params = new URLSearchParams({q, page, offline});
    const res = await fetch(`${API_BASE_URL}/api/v1/news?${params}`);
    if (!res.ok) {
        throw new Error(`API request failed with status ${res.status}`);
    }
    return res.json();
}
