// Relative to this module so the UI and API share an origin and context path.
const appRoot = new URL("../", import.meta.url);
const entryUrl = new URL("entry", appRoot);

export function urlForShortUrl(shortUrl) {
    const url = new URL(entryUrl);
    url.searchParams.set("shortUrl", shortUrl);
    return url;
}

export async function listEntries() {
    const response = await fetch(appRoot, { headers: { Accept: "application/json" } });
    if (!response.ok) throw new Error("Could not load saved URLs.");
    return response.json();
}

export async function createEntry(longUrl) {
    const response = await fetch(entryUrl, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ long_url: longUrl })
    });
    if (!response.ok) throw new Error("Could not create the short URL.");
    return response.json();
}

export async function getClickCount(shortUrl) {
    const url = new URL("entry/clicks", appRoot);
    url.searchParams.set("shortUrl", shortUrl);
    const response = await fetch(url, {
        headers: { Accept: "application/json" },
        cache: "no-store"
    });
    if (response.status === 404) throw new Error("That short URL was not found.");
    if (!response.ok) throw new Error("Could not load the click count.");
    return (await response.text()).trim();
}

export async function deleteEntry(shortUrl) {
    const response = await fetch(urlForShortUrl(shortUrl), { method: "DELETE" });
    if (response.status === 404) throw new Error("That short URL was already removed. Refresh the list.");
    if (!response.ok) throw new Error("Could not delete the short URL.");
}
