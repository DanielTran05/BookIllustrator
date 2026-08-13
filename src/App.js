import { useReducer } from "react"; 
import cookies from "react-cookies";
import MyUserReducer from "./reducer/MyUserReducer";
import { BrowserRouter, Route, Routes } from "react-router-dom";
import 'bootstrap/dist/css/bootstrap.min.css';
import { Footer, Header } from "./components/Header";
import { MyUserContext } from "./configs/Context";
import './GradionStyles.css';
import Home from "./screens/Home";
import CreateProject from "./screens/CreateProject";
import ProjectDetail from "./screens/ProjectDetail";

const App = () => {
const [user, dispatch] = useReducer(MyUserReducer, cookies.load('user') || null);

  return(
  <MyUserContext.Provider value={[user, dispatch]}>
    <BrowserRouter>
      <Header/>
        <Routes>
          <Route path="/projects" element={<Home/>}/>,
          <Route path="/projects/new" element={<CreateProject/>}/>,
          <Route path="/projects/:id" element={<ProjectDetail/>}/>,
        </Routes>
      <Footer/>
    </BrowserRouter>
  </MyUserContext.Provider>
    
  )

}

export default App;