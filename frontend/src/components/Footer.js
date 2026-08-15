import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';

const ProjectList = () => {
  const [projects, setProjects] = useState([]);
  const [loading, setLoading] = useState(true);
  const navigate = useNavigate();

  useEffect(() => {
    const fetchProjects = async () => {
      try {
        const response = await fetch('/api/projects'); // Đảm bảo cấu hình proxy trong package.json để tránh lỗi CORS
        if (response.ok) {
          const data = await response.json();
          setProjects(data);
        }
      } catch (error) {
        console.error("Failed to fetch projects", error);
      } finally {
        setLoading(false);
      }
    };
    fetchProjects();
  }, []);

  if (loading) {
    return (
      <div className="center-page">
        <span className="spinner"></span>
      </div>
    );
  }

  return (
    <div className="app-body">
      <div className="list-head">
        <h2>Your projects</h2>
        <button className="gd-btn gd-btn-primary" onClick={() => navigate('/projects/new')}>
          + New project
        </button>
      </div>

      {projects.length === 0 ? (
        <div className="empty-state">
          <p style={{ margin: 0 }}>No projects yet.</p>
        </div>
      ) : (
        <div className="project-list">
          {projects.map((p, i) => (
            <div
              key={p.id}
              className="project-row"
              style={{ '--stagger': `${i * 45}ms` }}
              tabIndex="0"
              onClick={() => navigate(`/projects/${p.id}`)}
              onKeyDown={(e) => e.key === 'Enter' && navigate(`/projects/${p.id}`)}
            >
              <div className="title">
                <h4>{p.title}</h4>
                <span className="meta">
                  Created {new Date(p.createdAt).toLocaleDateString()} · {p.status === 'DONE' ? 'All steps complete' : 'In progress'}
                </span>
              </div>
              
              {/* Trạng thái hiển thị */}
              {p.status === 'DONE' ? (
                <span className="gd-pill ink">Done</span>
              ) : p.status === 'DRAFT' ? (
                <span className="gd-pill gray">Draft</span>
              ) : (
                <span className="gd-pill"><span className="dot"></span>In progress</span>
              )}
            </div>
          ))}
        </div>
      )}
    </div>
  );
};

export default ProjectList;