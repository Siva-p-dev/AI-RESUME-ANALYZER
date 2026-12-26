import { useEffect, useState } from 'react';
import api from '../services/api';
import { useAuth } from '../context/AuthContext';

const INDUSTRIES = [
  'IT and Software Development',
  'Medical and Healthcare',
  'Business and Management',
  'Sales and Marketing',
  'Finance and Accounting',
  'Education',
  'Mechanical Engineering',
  'Civil Engineering',
  'Electrical Engineering',
  'Hospitality',
  'Other professions'
];

export default function ProfilePage() {
  const { updateUser } = useAuth();
  const [form, setForm] = useState({
    fullName: '',
    email: '',
    industryPreference: 'Other professions',
    targetRole: '',
    phone: '',
    location: '',
    professionalBio: ''
  });
  const [saving, setSaving] = useState(false);
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');

  useEffect(() => {
    api.get('/profile')
      .then((res) => setForm(res.data))
      .catch(() => setError('Failed to load profile.'));
  }, []);

  const handleSave = async (e) => {
    e.preventDefault();
    setSaving(true);
    setMessage('');
    setError('');
    try {
      const res = await api.put('/profile', form);
      setForm(res.data);
      updateUser(res.data);
      setMessage('Profile updated successfully.');
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to update profile.');
    } finally {
      setSaving(false);
    }
  };

  return (
    <div style={{ maxWidth: '720px' }}>
      <h1 style={{ fontSize: '1.6rem', fontWeight: 800, marginBottom: '0.35rem' }}>Candidate Profile</h1>
      <p style={{ color: 'var(--text-muted)', marginBottom: '1.5rem', fontSize: '0.92rem' }}>
        Manage your industry preference and target career details.
      </p>

      {error && <div className="alert alert-error">{error}</div>}
      {message && <div className="alert alert-success">{message}</div>}

      <div className="card">
        <form onSubmit={handleSave}>
          <div className="grid-2">
            <div className="form-group">
              <label className="form-label">Full Name</label>
              <input
                type="text"
                className="form-control"
                required
                value={form.fullName || ''}
                onChange={(e) => setForm({ ...form, fullName: e.target.value })}
              />
            </div>

            <div className="form-group">
              <label className="form-label">Email</label>
              <input type="email" className="form-control" value={form.email || ''} disabled />
            </div>
          </div>

          <div className="grid-2">
            <div className="form-group">
              <label className="form-label">Primary Industry</label>
              <select
                className="form-control"
                value={form.industryPreference || 'Other professions'}
                onChange={(e) => setForm({ ...form, industryPreference: e.target.value })}
              >
                {INDUSTRIES.map((ind) => (
                  <option key={ind} value={ind}>{ind}</option>
                ))}
              </select>
            </div>

            <div className="form-group">
              <label className="form-label">Target Role</label>
              <input
                type="text"
                className="form-control"
                value={form.targetRole || ''}
                onChange={(e) => setForm({ ...form, targetRole: e.target.value })}
              />
            </div>
          </div>

          <div className="grid-2">
            <div className="form-group">
              <label className="form-label">Phone</label>
              <input
                type="text"
                className="form-control"
                value={form.phone || ''}
                onChange={(e) => setForm({ ...form, phone: e.target.value })}
              />
            </div>

            <div className="form-group">
              <label className="form-label">Location</label>
              <input
                type="text"
                className="form-control"
                value={form.location || ''}
                onChange={(e) => setForm({ ...form, location: e.target.value })}
              />
            </div>
          </div>

          <div className="form-group">
            <label className="form-label">Professional Summary / Bio</label>
            <textarea
              className="form-control"
              rows={4}
              value={form.professionalBio || ''}
              onChange={(e) => setForm({ ...form, professionalBio: e.target.value })}
            />
          </div>

          <button type="submit" className="btn btn-primary" disabled={saving}>
            {saving ? 'Saving...' : 'Save Changes'}
          </button>
        </form>
      </div>
    </div>
  );
}
