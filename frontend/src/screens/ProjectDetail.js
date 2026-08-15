import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import Apis, { endpoints } from '../configs/Apis';
import '../GradionStyles.css';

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

  const [isGenerating, setIsGenerating] = useState(false);
  const [showTextModal, setShowTextModal] = useState(false);

  const fetchProjectDetail = async () => {
    try {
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

  useEffect(() => {
    let pollingTimer;

    const isRunning = project?.steps?.some(
      (s) => s.status === 'RUNNING' || s.status === 'IN_PROGRESS'
    );

    if (isRunning) {
      setIsGenerating(true);
      
      pollingTimer = setInterval(() => {
        fetchProjectDetail();
      }, 2000);
    } else {
      setIsGenerating(false);
    }

    return () => {
      if (pollingTimer) clearInterval(pollingTimer);
    };
  }, [project]);

  const getCurrentStep = () => {
    if (!project || !project.steps) return null;
    
    let active = project.steps.find(
      (s) => s.status === 'RUNNING' || s.status === 'IN_PROGRESS' || s.status === 'FAILED'
    );
    
    if (!active) {
       active = project.steps.find((s) => s.status === 'PENDING');
    }
    
    return active;
  };

  const handleRunStep = async (stepType) => {
    setIsGenerating(true);
    try {
      const requestBody = {};
      if (stepType === 'STYLE') {
        const styleInput = document.getElementById('style-input');
        if (styleInput && styleInput.value.trim() !== '') {
          requestBody.customStyle = styleInput.value.trim();
        }
      }

      await Apis.post(`${endpoints['projects']}/${id}/steps/${stepType}/generate`, requestBody);
      
      await fetchProjectDetail();
      
    } catch (err) {
      console.error(err);
      alert(err.response?.data?.message || "Có lỗi xảy ra khi bắt đầu sinh dữ liệu!");
      setIsGenerating(false);
    }
  };

  if (loading) return <div className="center-page"><span className="spinner"></span></div>;
  if (error || !project) return <div className="center-page"><p>{error}</p></div>;

  const currentStep = getCurrentStep();
  const isDone = project.status === 'DONE' || !currentStep;

  return (
    <div className="app-body">
      <button className="back-link" style={{ background: 'none', border: 'none', padding: 0 }} onClick={() => navigate('/projects')}>
        ← Back to projects
      </button>
      <h2 style={{ fontSize: '22px', marginBottom: '4px' }}>{project.title}</h2>
      <p className="meta" style={{ marginBottom: '24px' }}>
        Created {new Date(project.createdAt).toLocaleDateString()}
      </p>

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
        <div>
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
                  disabled={isGenerating || currentStep.status === 'IN_PROGRESS' || currentStep.status === 'RUNNING'}
                  onClick={() => handleRunStep(currentStep.type)}
                >
                  {isGenerating && currentStep.status === 'FAILED' ? 'Regenerating…' : 
                  isGenerating || currentStep.status === 'RUNNING' ? 'Generating…' : 
                  currentStep.status === 'FAILED' ? `Regenerate ${STEP_CONFIG[currentStep.type]}` : 
                  `Generate ${STEP_CONFIG[currentStep.type]}`}
                  
                  {!isGenerating && currentStep.status !== 'FAILED' && currentStep.status !== 'RUNNING' && <span className="gd-arrow">→</span>}
                </button>
              </>
            )}
          </div>

          <div style={{ marginTop: '32px' }}>

            {project.chapters && project.chapters.length > 0 && (
              <div style={{ marginBottom: '40px' }}>
                <h3 style={{ fontSize: '18px', marginBottom: '16px' }}>
                  Chapters ({project.chapters.length})
                </h3>
                <div className="entity-grid chapter-grid">
                  {project.chapters.map((chap) => (
                    <div key={chap.id} className="entity-card">
                      <div className="art-frame">
                        {chap.illustrationPath ? (
                          <img src={`${process.env.REACT_APP_API_BASE_URL}/api/images/illustrations/${chap.id}`} alt={chap.name} />
                        ) : (
                          <span className="empty-state">NOT GENERATED YET</span>
                        )}
                      </div>
                      <div className="card-info">
                        <h4>{chap.name}</h4>
                        <p>{chap.prompt}</p>
                      </div>
                    </div>
                  ))}
                </div>
              </div>
            )}

            {project.characters && project.characters.length > 0 && (
              <div>
                <h3 style={{ fontSize: '18px', marginBottom: '16px' }}>
                  Characters ({project.characters.length})
                </h3>
                <div className="entity-grid character-grid">
                  {project.characters.map((char) => (
                    <div key={char.id} className="entity-card">
                      <div className="art-frame">
                        {char.portraitPath ? (
                          <img src={`${process.env.REACT_APP_API_BASE_URL}/api/images/portraits/${char.id}`} alt={char.name} />
                        ) : (
                          <span className="empty-state">NOT GENERATED YET</span>
                        )}
                      </div>
                      <div className="card-info">
                        <h4>{char.name}</h4>
                        <p>{char.prompt}</p>
                      </div>
                    </div>
                  ))}
                </div>
              </div>
            )}
          </div>
        </div>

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