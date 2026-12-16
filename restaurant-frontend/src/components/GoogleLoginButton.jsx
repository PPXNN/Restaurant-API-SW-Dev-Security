import { useEffect, useRef } from "react";
import api from "../api/axios";
import { useNavigate } from "react-router-dom";

// Lab 9: kept in .env (VITE_GOOGLE_CLIENT_ID), not in the code
const GOOGLE_CLIENT_ID = import.meta.env.VITE_GOOGLE_CLIENT_ID;

export default function GoogleLoginButton() {
  const buttonRef = useRef(null);
  const navigate = useNavigate();

  useEffect(() => {
    const handleCredentialResponse = async (response) => {
      try {
        // response.credential is a JWT (Google ID token)
        await api.post("/api/auth/google", {
          credential: response.credential,
        });

        console.log("Logged in via Google");
        navigate("/restaurant"); // redirect after login
      } catch (err) {
        console.error("Google login failed", err);
        alert("Google login failed");
      }
    };

    // The Google script loads async, so wait until it is ready
    let timer;
    const render = () => {
      if (!window.google || !buttonRef.current) {
        timer = setTimeout(render, 100);
        return;
      }

      window.google.accounts.id.initialize({
        client_id: GOOGLE_CLIENT_ID,
        callback: handleCredentialResponse,
      });

      window.google.accounts.id.renderButton(buttonRef.current, {
        theme: "outline",
        size: "large",
        text: "continue_with",
        shape: "rectangular",
        width: 240,
      });
    };

    render();
    return () => clearTimeout(timer);
  }, [navigate]);

  return <div ref={buttonRef}></div>;
}
