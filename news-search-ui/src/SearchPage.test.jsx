import React from "react";
import { render, screen, fireEvent, waitFor } from "@testing-library/react";
import SearchPage from "./SearchPage";
import { getNews } from "./api/client";
import { describe, it, expect, vi, beforeEach } from "vitest";

vi.mock("./api/client", () => ({
    getNews: vi.fn()
}));

describe("SearchPage Component", () => {
    beforeEach(() => {
        vi.clearAllMocks();
    });

    it("fetches and displays news on Search click", async () => {
        getNews.mockResolvedValue({
            body: {
                content: [
                    { title: "News 1", url: "#", description: "Desc 1", source: "Source A", publishedAt: "2025-08-14" },
                    { title: "News 2", url: "#", description: "Desc 2", source: "Source B", publishedAt: "2025-08-14" }
                ]
            },
            totalPages: 1,
            timeTakenMs: 123
        });

        render(<SearchPage />);

        fireEvent.change(screen.getByRole("textbox"), { target: { value: "test" } });
        fireEvent.click(screen.getByRole("button", { name: /search/i }));

        await waitFor(() => {
            expect(screen.getByText("News 1")).toBeInTheDocument();
            expect(screen.getByText("News 2")).toBeInTheDocument();
        });
    });

    it("navigates pages when Next and Prev are clicked", async () => {
        getNews.mockResolvedValueOnce({
            body: { content: [{ title: "News 1", url: "#", description: "Desc 1", source: "Source A", publishedAt: "2025-08-14" }] },
            totalPages: 2,
            timeTakenMs: 100
        });

        getNews.mockResolvedValueOnce({
            body: { content: [{ title: "News 2", url: "#", description: "Desc 2", source: "Source B", publishedAt: "2025-08-14" }] },
            totalPages: 2,
            timeTakenMs: 110
        });

        render(<SearchPage />);

        await waitFor(() => {
            expect(screen.getByText("News 1")).toBeInTheDocument();
        });

        fireEvent.click(screen.getByRole("button", { name: /next/i }));

        await waitFor(() => {
            expect(screen.getByText("News 2")).toBeInTheDocument();
        });

        getNews.mockResolvedValueOnce({
            body: { content: [{ title: "News 1", url: "#", description: "Desc 1", source: "Source A", publishedAt: "2025-08-14" }] },
            totalPages: 2,
            timeTakenMs: 120
        });

        fireEvent.click(screen.getByRole("button", { name: /prev/i }));

        await waitFor(() => {
            expect(screen.getByText("News 1")).toBeInTheDocument();
        });
    });
});
