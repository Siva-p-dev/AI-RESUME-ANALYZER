import api from './api';

export const analyticsService = {
  getAnalysisHistory: async () => {
    const res = await api.get('/analysis/history');
    return res.data || [];
  },

  getAnalysisById: async (analysisId) => {
    const res = await api.get(`/analysis/${analysisId}`);
    return res.data;
  },

  getLatestAnalysis: async () => {
    const history = await analyticsService.getAnalysisHistory();
    if (!history.length) return null;
    return analyticsService.getAnalysisById(history[0].id);
  },

  getRecommendedJobs: async (analysisId) => {
    const url = analysisId ? `/recommendations/jobs?analysisId=${analysisId}` : '/recommendations/jobs';
    const res = await api.get(url);
    return res.data || [];
  },

  getSkillGaps: async (analysisId) => {
    const url = analysisId ? `/recommendations/skills?analysisId=${analysisId}` : '/recommendations/skills';
    const res = await api.get(url);
    return res.data || [];
  },

  getMatchingHistory: async () => {
    const res = await api.get('/matching/history');
    return res.data || [];
  }
};
