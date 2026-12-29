import { useEffect, useRef, useState } from 'react'

function LifecycleDemo({ label }) {
  useEffect(() => {
    console.log('Mounted (componentDidMount equivalent):', label)
    return () => console.log('Unmounted (componentWillUnmount equivalent):', label)
  }, [])

  useEffect(() => {
    console.log('Updated (componentDidUpdate equivalent):', label)
  }, [label])

  return <p style={{ padding: 10, background: '#eff6ff', borderRadius: 6 }}>Active label: <strong>{label}</strong> (open browser console to see lifecycle logs)</p>
}

export default function App() {
  const inputRef = useRef(null)
  const boxRef = useRef(null)
  const [text, setText] = useState('')
  const [submitted, setSubmitted] = useState('')
  const [showChild, setShowChild] = useState(true)
  const [ticks, setTicks] = useState(0)

  const handleSubmit = (e) => {
    e.preventDefault()
    setSubmitted(`Controlled: "${text}" | Ref value: "${inputRef.current?.value}"`)
  }

  const highlightBox = () => {
    if (boxRef.current) {
      boxRef.current.style.background = '#fef3c7'
      boxRef.current.style.borderColor = '#d97706'
    }
  }

  return (
    <div style={{ maxWidth: 760, margin: '2rem auto', fontFamily: 'system-ui, sans-serif', display: 'grid', gap: 18 }}>
      <h1>Day 17 – Events, Refs &amp; Lifecycle</h1>

      <form onSubmit={handleSubmit} style={{ padding: 16, border: '1px solid #cbd5e1', borderRadius: 8 }}>
        <h2>onClick / onChange / onSubmit + useRef</h2>
        <input ref={inputRef} value={text} onChange={(e) => setText(e.target.value)} placeholder="Type student name..." style={{ padding: 8, width: 260 }} />{' '}
        <button type="button" onClick={() => inputRef.current?.focus()}>Focus Input (useRef)</button>{' '}
        <button type="submit">Submit</button>
        {submitted && <p style={{ marginTop: 10 }}><strong>{submitted}</strong></p>}
      </form>

      <div ref={boxRef} style={{ padding: 16, border: '2px solid #94a3b8', borderRadius: 8 }}>
        <p>DOM access using <code>useRef</code></p>
        <button onClick={highlightBox}>Highlight This Box</button>
      </div>

      <section style={{ padding: 16, border: '1px solid #cbd5e1', borderRadius: 8 }}>
        <h2>useEffect (Mount / Update / Unmount)</h2>
        <button onClick={() => setTicks((t) => t + 1)}>Trigger Update ({ticks})</button>{' '}
        <button onClick={() => setShowChild((s) => !s)}>{showChild ? 'Unmount' : 'Mount'} Child</button>
        {showChild && <LifecycleDemo label={`Render #${ticks}`} />}
      </section>
    </div>
  )
}
