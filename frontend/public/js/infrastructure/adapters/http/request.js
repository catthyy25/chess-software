export const requestTo = service => async (method, path, body) => {
    const response = await fetch(path, {method, body: body && JSON.stringify(body)});
    const text = await response.text();
    if (response.status === 503) throw new Error(text);
    if (response.status >= 500) throw new Error(`The ${service} service is not available`);
    if (!response.ok) throw new Error(text);
    return text;
};

export const jsonFrom = async response => JSON.parse(await response);
