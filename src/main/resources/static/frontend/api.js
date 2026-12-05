// Relative to this module so the UI and API share an origin and context path.
const appRoot = new URL("../", import.meta.url);
const entryUrl = new URL("entry", appRoot);

function urlForShortUrl(shortUrl) {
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

export async function findDestination(shortUrl) {
    const response = await fetch(urlForShortUrl(shortUrl), { headers: { Accept: "text/plain" } });
    if (response.status === 404) throw new Error("That short URL was not found.");
    if (!response.ok) throw new Error("Could not find the destination.");
    return response.text();
}

export async function deleteEntry(shortUrl) {
    const response = await fetch(urlForShortUrl(shortUrl), { method: "DELETE" });
    if (response.status === 404) throw new Error("That short URL was already removed. Refresh the list.");
    if (!response.ok) throw new Error("Could not delete the short URL.");
}
