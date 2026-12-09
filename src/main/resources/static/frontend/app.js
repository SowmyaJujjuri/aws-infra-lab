import { createEntry, deleteEntry, getClickCount, listEntries, urlForShortUrl } from "./api.js";

const entries = document.querySelector("#entries");
const entryCount = document.querySelector("#entry-count");
const listStatus = document.querySelector("#list-status");
const refresh = document.querySelector("#refresh");

function showMessage(element, message, isError = false) {
    element.textContent = message;
    element.dataset.error = String(isError);
}

function isWebUrl(value) {
    try {
        const url = new URL(value);
        return url.protocol === "http:" || url.protocol === "https:";
    } catch {
        return false;
    }
}

function button(label, className, handler) {
    const element = document.createElement("button");
    element.type = "button";
    element.textContent = label;
    element.className = className;
    element.addEventListener("click", handler);
    return element;
}

function renderEntry(entry) {
    const row = document.createElement("li");
    row.className = "entry";

    const text = document.createElement("div");
    text.className = "entry-text";
    const shortUrl = document.createElement("span");
    shortUrl.className = "short";
    shortUrl.textContent = entry.short_url;
    const destination = document.createElement("p");
    destination.className = "destination";
    destination.textContent = entry.long_url;
    const clickStatus = document.createElement("p");
    clickStatus.className = "status";
    clickStatus.setAttribute("role", "status");
    text.append(shortUrl, destination, clickStatus);

    const actions = document.createElement("div");
    actions.className = "actions";
    const checkClicks = button("Check clicks", "secondary", async () => {
        checkClicks.disabled = true;
        showMessage(clickStatus, "Loading click count…");
        try {
            const count = await getClickCount(entry.short_url);
            showMessage(clickStatus, count === "1" ? "1 click" : `${count} clicks`);
        } catch (error) {
            showMessage(clickStatus, error.message, true);
        } finally {
            checkClicks.disabled = false;
        }
    });
    checkClicks.setAttribute("aria-label", `Check clicks for ${entry.short_url}`);

    const copy = button("Copy", "secondary", async () => {
        try {
            await navigator.clipboard.writeText(entry.short_url);
            showMessage(listStatus, "Short URL copied.");
        } catch {
            showMessage(listStatus, "Could not copy automatically. Select the short URL to copy it.", true);
        }
    });
    copy.setAttribute("aria-label", `Copy ${entry.short_url}`);

    const remove = button("Delete", "danger", async () => {
        if (!window.confirm(`Delete ${entry.short_url}?`)) return;
        remove.disabled = true;
        try {
            await deleteEntry(entry.short_url);
            await loadEntries();
            if (!refresh.disabled) refresh.focus();
        } catch (error) {
            showMessage(listStatus, error.message, true);
        } finally {
            remove.disabled = false;
        }
    });
    remove.setAttribute("aria-label", `Delete ${entry.short_url}`);
    actions.append(checkClicks, copy, remove);
    row.append(text, actions);
    return row;
}

let latestLoad = 0;

async function loadEntries() {
    const load = ++latestLoad;
    refresh.disabled = true;
    showMessage(listStatus, "Loading saved URLs…");
    try {
        const saved = await listEntries();
        if (load !== latestLoad) return;
        entries.replaceChildren(...saved.map(renderEntry));
        entryCount.textContent = saved.length === 1 ? "1 URL" : `${saved.length} URLs`;
        showMessage(listStatus, saved.length ? "" : "No saved URLs yet.");
    } catch (error) {
        if (load === latestLoad) showMessage(listStatus, error.message, true);
    } finally {
        if (load === latestLoad) refresh.disabled = false;
    }
}

function handleForm(formId, inputId, statusId, submit) {
    const form = document.querySelector(formId);
    const input = document.querySelector(inputId);
    const status = document.querySelector(statusId);
    const submitButton = form.querySelector("button");

    form.addEventListener("submit", async (event) => {
        event.preventDefault();
        if (submitButton.disabled) return;
        const url = input.value.trim();
        if (!isWebUrl(url)) {
            showMessage(status, "Enter a URL starting with http:// or https://.", true);
            input.focus();
            return;
        }

        submitButton.disabled = true;
        showMessage(status, "Working…");
        try {
            await submit(url, input, status);
        } catch (error) {
            showMessage(status, error.message, true);
        } finally {
            submitButton.disabled = false;
        }
    });
}

handleForm("#create-form", "#long-url", "#create-status", async (url, input, status) => {
    const entry = await createEntry(url);
    if (input.value.trim() === url) input.value = "";
    showMessage(status, `Created ${entry.short_url}`);
    await loadEntries();
});

handleForm("#lookup-form", "#short-url", "#lookup-status", (shortUrl, input, status) => {
    window.open(urlForShortUrl(shortUrl).href, "_blank", "noopener,noreferrer");
    showMessage(status, "");
});

refresh.addEventListener("click", loadEntries);
loadEntries();
