import { useEffect, useMemo, useState } from "react";
import { AuthContext } from "./auth";
import { form, request } from "../services/cineMoodApi";

export function AuthProvider({ children }) {
  const [user,setUser]=useState(null);const [ready,setReady]=useState(()=>!localStorage.getItem("cinemood:session-token"));
  useEffect(()=>{if(!localStorage.getItem("cinemood:session-token"))return;request("/auth/me").then(setUser).catch(()=>localStorage.removeItem("cinemood:session-token")).finally(()=>setReady(true));},[]);
  const value=useMemo(()=>({user,ready,async signUp(data){try{await request("/auth/signup",{method:"POST",body:form(data)});return null;}catch(e){return e.message;}},async signIn(data){try{const result=await request("/auth/login",{method:"POST",body:form(data)});localStorage.setItem("cinemood:session-token",result.token);setUser(result.user);return null;}catch(e){return e.message;}},async signOut(){const token=localStorage.getItem("cinemood:session-token");try{if(token)await request("/auth/logout",{method:"POST"});}finally{localStorage.removeItem("cinemood:session-token");setUser(null);}}}),[user,ready]);
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}
