import { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import api from '../api/client';

interface TestCasePreview {
  input: string;
  expectedOutput: string;
}

interface ChallengeDetailData {
  id: number;
  title: string;
  description: string;
  difficulty: string;
  methodSignature: string;
  starterCode: string;
  visibleTestCases: TestCasePreview[];
}

interface TestCaseResult {
  input: string;
  expected: string;
  actual: string;
  passed: boolean;
  hidden: boolean;
}

interface SubmissionResult {
  totalTests: number;
  passedTests: number;
  passedAll: boolean;
  xpAwarded: number;
  output: string;
  results: TestCaseResult[];
}

export default function ChallengeDetail() {
  const { id } = useParams();
  const [challenge, setChallenge] = useState<ChallengeDetailData | null>(null);
  const [code, setCode] = useState('');
  const [result, setResult] = useState<SubmissionResult | null>(null);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    api.get(`/challenges/${id}`).then((res) => {
      setChallenge(res.data);
      setCode(res.data.starterCode);
    });
  }, [id]);

  const handleSubmit = async () => {
    setSubmitting(true);
    setError(null);
    setResult(null);
    try {
      const res = await api.post(`/challenges/${id}/submit`, { code });
      setResult(res.data);
    } catch (err: any) {
      setError(err.response?.data?.message || 'Submission failed');
    } finally {
      setSubmitting(false);
    }
  };

  if (!challenge) return <p>Loading...</p>;

  return (
    <div style={{ maxWidth: 800, margin: '40px auto', fontFamily: 'sans-serif' }}>
      <h2>{challenge.title} <span style={{ fontSize: 14, color: '#888' }}>({challenge.difficulty})</span></h2>
      <p>{challenge.description}</p>
      <p><code>{challenge.methodSignature}</code></p>

      <h4>Sample test cases</h4>
      <ul>
        {challenge.visibleTestCases.map((tc, i) => (
          <li key={i}>Input: {tc.input} → Expected: {tc.expectedOutput}</li>
        ))}
      </ul>

      <h4>Your solution</h4>
      <textarea
        value={code}
        onChange={(e) => setCode(e.target.value)}
        rows={12}
        style={{ width: '100%', fontFamily: 'monospace', fontSize: 14, padding: 10 }}
      />

      <div style={{ marginTop: 10 }}>
        <button onClick={handleSubmit} disabled={submitting} style={{ padding: '8px 16px', cursor: 'pointer' }}>
          {submitting ? 'Running...' : 'Run & Submit'}
        </button>
      </div>

      {error && <p style={{ color: 'red' }}>{error}</p>}

      {result && (
        <div style={{ marginTop: 20, border: '1px solid #ddd', borderRadius: 6, padding: 12 }}>
          <h4>{result.passedAll ? `✅ All tests passed! +${result.xpAwarded} XP` : `${result.passedTests}/${result.totalTests} passed`}</h4>
          <ul>
            {result.results.map((r, i) => (
              <li key={i} style={{ color: r.passed ? 'green' : 'red' }}>
                {r.passed ? '✅' : '❌'} {r.hidden ? '(hidden test)' : `Input: ${r.input} → Expected: ${r.expected}, Got: ${r.actual}`}
              </li>
            ))}
          </ul>
          {!result.results.length && <pre style={{ whiteSpace: 'pre-wrap', color: '#a00' }}>{result.output}</pre>}
        </div>
      )}
    </div>
  );
}
