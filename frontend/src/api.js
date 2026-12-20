async function request(path = '', { method = 'GET', body, signal, expectText = false } = {}) {
  const response = await fetch('/intersection' + path, {
    method,
    signal,
    ...(body === undefined ? {} : {
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(body),
    }),
  });

  if (!response.ok) {
    throw new Error('HTTP ' + response.status);
  }

  if (method === 'DELETE' || response.status === 204) {
    return;
  }

  const text = await response.text();
  if (!text) return null;
  return expectText ? text : JSON.parse(text);
}

export const listIntersections = (signal) => request('/all', { signal });
export const getIntersectionState = (id, signal) => request('/' + id + '/state', { signal, expectText: true });
export const createIntersection = (payload) => request('', { method: 'POST', body: payload });
export const deleteIntersection = (id) => request('/' + id, { method: 'DELETE' });
export const setTrafficLight = (id, roadIndex, green) => request('/' + id + '/light', { method: 'PUT', body: { roadIndex, green } });
export const setRoadSign = (id, roadIndex, signType) => request('/' + id + '/sign', { method: 'PUT', body: { roadIndex, signType } });
export const addVehicle = (id, payload) => request('/' + id + '/vehicle', { method: 'POST', body: payload });
export const stepSimulation = (id) => request('/' + id + '/step', { method: 'POST' });