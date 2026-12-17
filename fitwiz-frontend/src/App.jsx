import { Box, Button } from "@mui/material";
import { useContext, useEffect, useState } from "react";
import { AuthContext } from "react-oauth2-code-pkce";
import { BrowserRouter as Router, Navigate, Route, Routes } from "react-router";
import { setAccessToken } from "./services/api";
import ActivityForm from "./components/ActivityForm";
import ActivityList from "./components/ActivityList";
import ActivityDetail from "./components/ActivityDetail";

const ActivitiesPage = () => {
  const [refreshKey, setRefreshKey] = useState(0);
  return(<Box component="section" sx ={{ p:2, border: '1px dashed grey'}}>
    <ActivityForm onActivityAdded = {() => setRefreshKey((value) => value + 1)} />
    <ActivityList refreshKey={refreshKey} />
  </Box>)
}

function App() {
  const { token, logIn, logOut } = useContext(AuthContext);
  // Set this synchronously so child effects never make their first request without the token.
  setAccessToken(token);

  useEffect(() => {
    // Clear credentials persisted by the previous localStorage based implementation.
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    localStorage.removeItem('userId');
  }, []);

  return (
    <Router>
      {!token ? (
      <Button variant="contained" color="#dc004e"
              onClick={() => {
                logIn();
              }}> LOGIN </Button>
              ) : (
                // <div>
                //   <pre>{JSON.stringify(tokenData, null, 2)}</pre>
                //   <pre>{JSON.stringify(token, null, 2)}</pre>
                // </div>

                <Box component="section" sx={{ p: 2, border: '1px dashed grey'}}>
                    <Button variant="contained" color="secondary" onClick={logOut}>
                    Logout
                  </Button>
                  <Routes>
                    <Route path="/activities" element={<ActivitiesPage />}/>
                    <Route path="activities/:id" element={<ActivityDetail />}/>
                    <Route path="/" element={token ? <Navigate to = "activities" replace /> : <div>Welocme! Please Login</div>}/>
                  </Routes>
                </Box>
              )}
    </Router>
  )
}

export default App
