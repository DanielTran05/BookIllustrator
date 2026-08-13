import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import Apis, { endpoints } from '../configs/Apis';
import '../GradionStyles.css';

// Cấu hình label cho các bước
const STEP_CONFIG = {
  STYLE: 'Style',
  CHARACTERS: 'Characters',
  PORTRAITS: 'Portraits',
  CHAPTERS: 'Chapters',
  ILLUSTRATIONS: 'Illustrations'
};

const ProjectDetail = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const [project, setProject] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  
  // State quản lý việc gọi API chạy step
  const [isGenerating, setIsGenerating] = useState(false);
  // State quản lý Modal xem text
  const [showTextModal, setShowTextModal] = useState(false);

  // 1. Fetch dữ liệu Project Detail
  const fetchProjectDetail = async () => {
    try {
      // Giả định bạn truyền thêm id vào path
      const response = await Apis.get(`${endpoints['projects']}/${id}`);
      setProject(response.data);
    } catch (err) {
      console.error("Lỗi lấy chi tiết project:", err);
      setError("Không thể tải thông tin dự án.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchProjectDetail();
  }, [id]);

  // 2. Xác định bước hiện tại đang cần xử lý (Bước đầu tiên có status = PENDING hoặc IN_PROGRESS)
  const getCurrentStep = () => {
    if (!project || !project.steps) return null;
    return project.steps.find(
      (s) => s.status === 'PENDING' || s.status === 'IN_PROGRESS' || s.status === 'FAILED'
    );
  };

  // 3. Xử lý gọi API sinh dữ liệu (Style, Characters,...)
  const handleRunStep = async (stepType) => {
    setIsGenerating(true);
    try {
      // TODO: Gọi API tương ứng với stepType (POST /projects/{id}/generate-style, v.v...)
      // await Apis.post(`/projects/${id}/steps/${stepType}/run`);
      
      // Tạm thời setTimeout giả lập gọi API, sau đó fetch lại data mới từ BE
      setTimeout(() => {
        fetchProjectDetail(); 
        setIsGenerating(false);
      }, 2000);
    } catch (err) {
      alert("Có lỗi xảy ra khi sinh dữ liệu!");
      setIsGenerating(false);
    }
  };

  // Render UI Loading / Lỗi
  if (loading) return <div className="center-page"><span className="spinner"></span></div>;
  if (error || !project) return <div className="center-page"><p>{error}</p></div>;

  const currentStep = getCurrentStep();
  const isDone = project.status === 'DONE' || !currentStep;

  return (
    <div className="app-body">
      {/* Nút quay lại & Tiêu đề */}
      <button className="back-link" style={{ background: 'none', border: 'none', padding: 0 }} onClick={() => navigate('/projects')}>
        ← Back to projects
      </button>
      <h2 style={{ fontSize: '22px', marginBottom: '4px' }}>{project.title}</h2>
      <p className="meta" style={{ marginBottom: '24px' }}>
        Created {new Date(project.createdAt).toLocaleDateString()}
      </p>

      {/* STEPPER: Dựa hoàn toàn vào mảng steps từ Backend */}
      <div className="stepper">
        {project.steps.map((step, index) => {
          const isSucceeded = step.status === 'SUCCEEDED';
          const isCurrent = currentStep && currentStep.type === step.type;
          
          let stepClass = 'pending';
          if (isSucceeded) stepClass = 'done';
          else if (isCurrent) stepClass = 'current';

          return (
            <React.Fragment key={step.type}>
              <div className={`step ${stepClass}`}>
                {isSucceeded ? (
                  <span className="gd-num-square done">✓</span>
                ) : (
                  <span className={`gd-num-square ${isCurrent ? '' : 'gray'}`}>{index + 1}</span>
                )}
                <span className="lbl">{STEP_CONFIG[step.type]}</span>
              </div>
              {index < project.steps.length - 1 && (
                <div className={`connector ${isSucceeded ? 'done' : ''}`}></div>
              )}
            </React.Fragment>
          );
        })}
      </div>

      <div className="detail-grid">
        {/* Cột trái: Panel Action & Danh sách Entity */}
        <div>
          {/* ACTION PANEL */}
          <div className="step-panel">
            {isDone ? (
              <>
                <div className="status-line" style={{ color: 'var(--grad-ink)' }}>
                  <span className="gd-num-square done" style={{ width: '20px', height: '20px', fontSize: '11px' }}>✓</span> 
                  All steps complete — nothing left to generate.
                </div>
                <p className="help">This project is done. Reopen it any time; nothing here regenerates automatically.</p>
              </>
            ) : (
              <>
                {isGenerating || currentStep.status === 'IN_PROGRESS' ? (
                  <div className="status-line">
                    <span className="spinner" style={{ width: '16px', height: '16px', borderWidth: '2px' }}></span> 
                    Generating {STEP_CONFIG[currentStep.type]}...
                  </div>
                ) : (
                  <div className="status-line" style={{ color: 'var(--grad-ink)' }}>
                    Ready for the next step: <b>{STEP_CONFIG[currentStep.type]}</b>.
                  </div>
                )}

                {currentStep.type === 'STYLE' && (
                  <div className="gd-field" style={{ marginBottom: '14px' }}>
                    <label htmlFor="style-input">Art style (optional)</label>
                    <input id="style-input" placeholder="Leave blank to let Gemini choose a style based on your book" />
                  </div>
                )}
                
                <button 
                  className="gd-btn gd-btn-primary" 
                  style={{ marginTop: '14px' }} 
                  disabled={isGenerating || currentStep.status === 'IN_PROGRESS'}
                  onClick={() => handleRunStep(currentStep.type)}
                >
                  {isGenerating ? 'Generating…' : `Generate ${STEP_CONFIG[currentStep.type]}`}
                  {!isGenerating && <span className="gd-arrow">→</span>}
                </button>
              </>
            )}
          </div>

          {/* CHUYỆN & NHÂN VẬT */}
          <div style={{ marginTop: '28px' }}>
            {/* Render Chapters */}
            {project.chapters && project.chapters.length > 0 && (
              <>
                <div className="panel-title"><h3>Chapters ({project.chapters.length})</h3></div>
                <div className="entity-grid" style={{ gridTemplateColumns: '1fr', marginBottom: '28px' }}>
                  {project.chapters.map((chap) => (
                    <div key={chap.id} className="entity-card">
                      <div className={`art chapter ${chap.illustrationPath ? '' : 'pending'}`}>
                        {chap.illustrationPath ? (
                          <img src={chap.illustrationPath} alt="Chapter Art" style={{ width: '100%', height: '100%', objectFit: 'cover' }} />
                        ) : (
                          <span className="placeholder-label muted">Not generated yet</span>
                        )}
                      </div>
                      <div className="body">
                        <h5>{chap.name}</h5>
                        <p>{chap.prompt}</p>
                      </div>
                    </div>
                  ))}
                </div>
              </>
            )}

            {/* Render Characters */}
            {project.characters && project.characters.length > 0 && (
              <>
                <div className="panel-title"><h3>Characters ({project.characters.length})</h3></div>
                <div className="entity-grid">
                  {project.characters.map((char) => (
                    <div key={char.id} className="entity-card">
                      <div className={`art ${char.portraitPath ? '' : 'pending'}`}>
                        {char.portraitPath ? (
                          <img src={char.portraitPath} alt="Character Art" style={{ width: '100%', height: '100%', objectFit: 'cover' }} />
                        ) : (
                          <span className="placeholder-label muted">Not generated yet</span>
                        )}
                      </div>
                      <div className="body">
                        <h5>{char.name}</h5>
                        <p>{char.prompt}</p>
                      </div>
                    </div>
                  ))}
                </div>
              </>
            )}
          </div>
        </div>

        {/* Cột phải: Thông tin Note (Style hoặc Book Text) */}
        <div>
          {project.style ? (
            <div className="side-note">
              <h5>Style</h5>
              <p>{project.style}</p>
            </div>
          ) : (
            <div className="side-note">
              <h5>Book text</h5>
              <p style={{ fontStyle: 'italic' }}>
                {project.bookText.length > 220 ? `${project.bookText.substring(0, 220)}...` : project.bookText}
              </p>
              {project.bookText.length > 220 && (
                <button type="button" className="gd-btn gd-btn-ghost gd-btn-sm" style={{ paddingLeft: 0, marginTop: '8px' }} onClick={() => setShowTextModal(true)}>
                  Read full text →
                </button>
              )}
            </div>
          )}
        </div>
      </div>

      {/* Modal hiển thị toàn bộ nội dung sách */}
      {showTextModal && (
        <div className="modal-overlay" onClick={() => setShowTextModal(false)}>
          <div className="modal-box" onClick={(e) => e.stopPropagation()}>
            <div className="modal-head">
              <h4 style={{ margin: 0 }}>Full book text</h4>
              <button className="modal-close" onClick={() => setShowTextModal(false)}>✕</button>
            </div>
            <div className="modal-body">{project.bookText}</div>
          </div>
        </div>
      )}
    </div>
  );
};

export default ProjectDetail;