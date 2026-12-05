/**
 * API service for traffic green-time allocation.
 * 
 * Set VITE_API_BASE_URL to the backend origin; empty uses the current origin.
 */

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || '';
const DEFAULT_TIMEOUT_MS = 8000;

/**
 * Fetch wrapper with timeout and robust error formatting
 */
async function apiRequest(endpoint, options = {}) {
  const url = `${API_BASE_URL.replace(/\/+$/, '')}/${endpoint.replace(/^\/+/, '')}`;
  
  const controller = new AbortController();
  const timeoutId = setTimeout(() => controller.abort(), options.timeout || DEFAULT_TIMEOUT_MS);
  
  const config = {
    ...options,
    signal: controller.signal,
    headers: {
      'Content-Type': 'application/json',
      'Accept': 'application/json',
      ...options.headers,
    },
  };

  try {
    const response = await fetch(url, config);
    clearTimeout(timeoutId);

    // Parse JSON or text
    let responseData;
    const contentType = response.headers.get('content-type') || '';
    if (contentType.includes('application/json')) {
      responseData = await response.json();
    } else {
      const text = await response.text();
      try {
        responseData = JSON.parse(text);
      } catch {
        responseData = { message: text };
      }
    }

    if (!response.ok) {
      const errorMessage = responseData?.message || responseData?.error || `HTTP Error ${response.status}: ${response.statusText}`;
      const err = new Error(errorMessage);
      err.status = response.status;
      err.data = responseData;
      throw err;
    }

    return responseData;
  } catch (error) {
    clearTimeout(timeoutId);

    if (error.name === 'AbortError') {
      const timeoutErr = new Error(`Request timed out after ${DEFAULT_TIMEOUT_MS / 1000} seconds. The backend at ${API_BASE_URL} took too long to respond.`);
      timeoutErr.isTimeout = true;
      timeoutErr.isNetworkError = true;
      throw timeoutErr;
    }

    if (error instanceof TypeError && error.message.toLowerCase().includes('failed to fetch')) {
      const backendOrigin = API_BASE_URL || 'the current origin';
      const connErr = new Error(`Unable to connect to backend at ${backendOrigin}. Ensure the backend service is running and CORS is enabled.`);
      connErr.isNetworkError = true;
      throw connErr;
    }

    throw error;
  }
}

/**
 * Send optimization request to backend
 * 
 * Payload: { north, south, east, west, availableGreenTime, minimumGreenTime,
 * maximumGreenTime, serviceRateVehiclesPerSecond, algorithm }
 */
export async function postOptimizeSignal(payload) {
  return apiRequest('/api/optimize', {
    method: 'POST',
    body: JSON.stringify(payload),
  });
}

export { API_BASE_URL };
