import { initializeApp, getApps, getApp } from "firebase/app";
import { getMessaging, getToken, onMessage, isSupported, type Messaging } from "firebase/messaging";

export const firebaseConfig = {
  apiKey: "AIzaSyCDP1OcxhTKnCiZVYcylconlFJkiZwMQWk",
  authDomain: "fireedgex.firebaseapp.com",
  projectId: "fireedgex",
  storageBucket: "fireedgex.firebasestorage.app",
  messagingSenderId: "141723298812",
  appId: "1:141723298812:web:d7fa0077ac381b380ca079",
};

export const VAPID_KEY =
  "BO6UO_QEmyiiakR8VOJux0I_1yj9LLec8D-huMNtdMVo6yHR_yptJ2FAeFfxaGiNn-O69SuZxdGmHICKkAlEYO4";

export const firebaseApp = getApps().length ? getApp() : initializeApp(firebaseConfig);

let _messaging: Messaging | null = null;

export async function getMessagingSafe(): Promise<Messaging | null> {
  if (typeof window === "undefined") return null;
  try {
    if (!(await isSupported())) return null;
    if (!_messaging) _messaging = getMessaging(firebaseApp);
    return _messaging;
  } catch {
    return null;
  }
}

export { getToken, onMessage };
