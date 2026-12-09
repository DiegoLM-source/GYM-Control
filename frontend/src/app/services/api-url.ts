declare global {
  interface Window {
    gymControlConfig?: {
      apiUrl?: string;
    };
  }
}

const localApiUrl = 'http://localhost:8080/api';
const configuredApiUrl =
  typeof window === 'undefined' ? undefined : window.gymControlConfig?.apiUrl;

export const API_URL = (configuredApiUrl || localApiUrl).replace(/\/+$/, '');
