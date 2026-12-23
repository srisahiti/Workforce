const originalFetch = window.fetch;
window.fetch = (url, options = {}) => {
    const token = document.cookie.match(/XSRF-TOKEN=([^;]+)/);
    const headers = new Headers(options.headers);
    if (token) headers.set("X-XSRF-TOKEN", decodeURIComponent(token[1]));
    return originalFetch(url, { ...options, headers });
};