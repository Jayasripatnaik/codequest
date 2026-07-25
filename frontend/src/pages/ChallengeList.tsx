import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import api from '../api/client';
import { useAuth } from '../context/AuthContext';

interface ChallengeSummary {
  id: number;
  title: string;
  difficulty: string;
}

export default function ChallengeList() {
  const [challenges, setChallenges] = useState<ChallengeSummary[]>([]);
  const { username, totalXp, logout } = useAuth();

  useEffect(() => {
    api.get('/challenges').then((res) => setChallenges(res.data));
  }, []);

  return (
    <div style={{ maxWidth: 600, margin: '40px auto', fontFamily: 'sans-serif' }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <h2>Challenges</h2>
        <div>
          <span style={{ marginRight: 12 }}>{username} · {totalXp} XP</span>
          <button onClick={logout}>Logout</button>
        </div>
      </div>
      <ul style={{ listStyle: 'none', padding: 0 }}>
        {challenges.map((c) => (
          <li key={c.id} style={{ border: '1px solid #ddd', borderRadius: 6, padding: 12, marginBottom: 10 }}>
            <Link to={`/challenges/${c.id}`} style={{ fontWeight: 'bold', textDecoration: 'none' }}>
              {c.title}
            </Link>
            <span style={{ marginLeft: 10, color: '#888' }}>{c.difficulty}</span>
          </li>
        ))}
      </ul>
    </div>
  );
}
