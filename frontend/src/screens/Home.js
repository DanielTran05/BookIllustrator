import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import Apis, { endpoints } from '../configs/Apis';

const Home = () => {
  const [projects, setProjects] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const navigate = useNavigate();

  useEffect(() => {
    const fetchProjects = async () => {
      try {
        const response = await Apis.get(endpoints['projects']);
        
        console.log("Dữ liệu thật từ Axios:", response.data);
        
        setProjects(response.data);
      } catch (err) {
        console.error("Fetch projects error:", err);
        setError(err.response?.data?.message || err.message || "Không thể tải danh sách dự án");
      } finally {
        setLoading(false);
      }
    };

    fetchProjects();
  }, []);

  const ORDERED_STEPS = ['STYLE', 'CHARACTERS', 'PORTRAITS', 'CHAPTERS', 'ILLUSTRATIONS'];
  const STEP_LABELS = {
    STYLE: 'Style',
    CHARACTERS: 'Characters',
    PORTRAITS: 'Portraits',
    CHAPTERS: 'Chapters',
    ILLUSTRATIONS: 'Illustrations'
  };

  // Helper: Lấy danh sách các bước ĐÃ HOÀN THÀNH (SUCCEEDED)
  const getCompletedSteps = (steps = []) => {
    return ORDERED_STEPS.filter(type => {
      const step = steps.find(s => s.type === type);
      return step && step.status === 'SUCCEEDED';
    });
  };

  const renderStatusBadge = (status) => {
    switch (status) {
      case 'DONE':
        return <span className="gd-pill ink">Done</span>;
      case 'IN_PROGRESS':
        return (
          <span className="gd-pill">
            <span className="dot"></span>In progress
          </span>
        );
      case 'DRAFT':
      default:
        return <span className="gd-pill gray">Draft</span>;
    }
  };

  const formatDate = (isoString) => {
    if (!isoString) return '';
    const date = new Date(isoString);
    return date.toLocaleDateString('vi-VN', {
      day: '2-digit',
      month: '2-digit',
      year: 'numeric',
    });
  };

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

      {error && <div className="gd-field err" style={{ marginBottom: '16px' }}>{error}</div>}

      {projects.length === 0 ? (
        <div className="empty-state">
          <p style={{ margin: 0 }}>No projects yet.</p>
          <button className="gd-btn gd-btn-primary" style={{ marginTop: '16px' }} onClick={() => navigate('/projects/new')}>
            + New project
          </button>
        </div>
      ) : (
        <div className="project-list">
          {projects.map((p, i) => {
            const completedStepTypes = getCompletedSteps(p.steps);
            
            // Nối chuỗi "Style + Characters done"
            let metaText = `Created ${formatDate(p.createdAt)}`;
            if (completedStepTypes.length > 0) {
              const labels = completedStepTypes.map(type => STEP_LABELS[type]);
              metaText += ` · ${labels.join(' + ')} done`;
            }

            return (
              <div
                key={p.id}
                className="project-row"
                style={{ '--stagger': `${i * 45}ms` }}
                tabIndex="0"
                onClick={() => navigate(`/projects/${p.id}`)}
                onKeyDown={(e) => e.key === 'Enter' && navigate(`/projects/${p.id}`)}
              >
                {/* TRÁI: Tiêu đề và Mô tả */}
                <div className="title">
                  <h4>{p.title}</h4>
                  <span className="meta">{metaText}</span>
                </div>
                
                {/* PHẢI: Thanh tiến trình và Nút trạng thái */}
                <div className="status-section">
                  {/* Chỉ hiển thị gạch ngang nếu project không phải là DRAFT */}
                  {p.status !== 'DRAFT' && (
                    <div className="mini-progress">
                      {ORDERED_STEPS.map((type, index) => {
                        const isDone = completedStepTypes.includes(type);
                        return <div key={index} className={`dash ${isDone ? 'done' : ''}`}></div>;
                      })}
                    </div>
                  )}
                  
                  {renderStatusBadge(p.status)}
                </div>
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
};

export default Home;