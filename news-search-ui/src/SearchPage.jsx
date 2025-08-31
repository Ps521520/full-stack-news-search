import React, { useState, useEffect } from "react";
import "./SearchPage.css";
import { getNews } from "./api/client.js";

function SearchPage() {
    const [q, setQ] = useState("");
    const [page, setPage] = useState(1);
    const [items, setItems] = useState([]);
    const [totalPages, setTotalPages] = useState(1);
    const [offline, setOffline] = useState(false);
    const [timeTaken, setTimeTaken] = useState(null);
    const [error, setError] = useState(null);

    async function fetchNews() {
        try {
            setError(null);
            const data = await getNews({ q, page, offline });
            setItems(data?.body?.content || []);
            setTotalPages(data.totalPages || 1);
            setTimeTaken(data?.timeTakenMs);
        } catch (err) {
            setError(err.message);
            setItems([]);
        }
    }

    useEffect(() => {
        fetchNews();
    }, [page, offline]);

    return (
        <div className="search-container">
            <h1 className="title">📰 News Search</h1>

            <div className="search-bar">
                <input
                    className="search-input"
                    value={q}
                    placeholder="Search news..."
                    onChange={(e) => setQ(e.target.value)}
                />
                <button className="search-btn" onClick={fetchNews}>
                    Search
                </button>
                <label className="checkbox-label">
                    <input
                        type="checkbox"
                        checked={offline}
                        onChange={() => setOffline(!offline)}
                    />{" "}
                    Offline
                </label>
            </div>

            {error && <div className="error-msg">⚠️ {error}</div>}
            <div className="time-taken">⏱ {timeTaken} ms</div>

            <div className="news-list">
                {items.map((it, idx) => (
                    <div key={idx} className="news-card">
                        <a href={it.url} target="_blank" rel="noreferrer" className="news-title">
                            {it.title}
                        </a>
                        <p className="news-desc">{it.description}</p>
                        <div className="news-meta">
                            <span>{it.source}</span> — <span>{it.publishedAt}</span>
                        </div>
                    </div>
                ))}
            </div>

            <div className="pagination">
                <button
                    className="page-btn"
                    onClick={() => setPage((p) => Math.max(1, p - 1))}
                    disabled={page === 1}
                >
                    ⬅ Prev
                </button>
                <span className="page-info">
                    Page {page} / {totalPages}
                </span>
                <button
                    className="page-btn"
                    onClick={() => setPage((p) => Math.min(totalPages, p + 1))}
                    disabled={page === totalPages}
                >
                    Next ➡
                </button>
            </div>
        </div>
    );
}

export default SearchPage;
