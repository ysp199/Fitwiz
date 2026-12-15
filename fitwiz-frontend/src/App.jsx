import { Button } from "@mui/material";
import { useContext } from "react";
import { AuthContext, useAuthContext } from "react-oauth2-code-pkce";
import { useDispatch } from "react-redux";
import { BrowserRouter as Router, Navigate, Route, Routes, useLocation  } from "react-router";

function App() {
  const { token, tokenData, logIn, logOut, isAuthenticated } = useContext(AuthContext);
  const dispatch = useDispatch();

  return (
    <Router>
      <Button variant="contained" color="#dc004e"> LOGIN </Button>
    </Router>
  )
}

export default App
