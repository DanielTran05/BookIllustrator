import { useEffect, useReducer, useState } from "react"; 
import MyUserReducer from "./reducer/MyUserReducer";
import { BrowserRouter, Route, Routes, Navigate } from "react-router-dom";
import 'bootstrap/dist/css/bootstrap.min.css';
import { Footer, Header } from "./components/Header";
import { MyUserContext } from "./configs/Context";
import { authApis, endpoints } from "./configs/Apis";
import './GradionStyles.css';
import Home from "./screens/Home";
import CreateProject from "./screens/CreateProject";
import ProjectDetail from "./screens/ProjectDetail";
import Login from "./screens/auth/Login";

const App = () => {
  const initUser = () => {
    const savedUser = localStorage.getItem('user');
    return savedUser ? JSON.parse(savedUser) : null; 
  };

  const [user, dispatch] = useReducer(MyUserReducer, initUser());
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const checkSession = async () => {
      // Thêm chốt chặn: Nếu đã có user trong localStorage thì tắt loading và ngừng luôn, không gọi API nữa
      if (localStorage.getItem('user')) {
        setLoading(false);
        return;
      }

      try {
        let res = await authApis().get(endpoints['current-user']);
        dispatch({ type: "LOGIN", payload: res.data });
      } catch (error) {
        dispatch({ type: "LOGOUT" });
      } finally {
        setLoading(false);
      }
    };
    checkSession();
  }, []);

  if (loading) {
    return (
      <div className="d-flex justify-content-center align-items-center vh-100">
        <div className="spinner-border text-primary" role="status">
          <span className="visually-hidden">Loading...</span>
        </div>
      </div>
    );
  }

  return(
    <MyUserContext.Provider value={[user, dispatch]}>
      <BrowserRouter>
        <Header/>
          <Routes>
            <Route path="/" element={<Navigate to={user ? "/projects" : "/login"} replace />} />
            
            <Route path="/login" element={!user ? <Login/> : <Navigate to="/projects" replace />} />
            
            <Route path="/projects" element={user ? <Home/> : <Navigate to="/login" replace />} />
            <Route path="/projects/new" element={user ? <CreateProject/> : <Navigate to="/login" replace />} />
            <Route path="/projects/:id" element={user ? <ProjectDetail/> : <Navigate to="/login" replace />} />
            
            <Route path="*" element={<Navigate to="/" replace />} />
          </Routes>
        <Footer/>
      </BrowserRouter>
    </MyUserContext.Provider>
  )
}

export default App;