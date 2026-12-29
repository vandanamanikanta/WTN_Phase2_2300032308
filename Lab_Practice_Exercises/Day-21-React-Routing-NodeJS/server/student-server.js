import http from 'http'
import fs from 'fs'
import path from 'path'
import { fileURLToPath } from 'url'

const __dirname = path.dirname(fileURLToPath(import.meta.url))
const logFile = path.join(__dirname, 'requests.log')

const students = [
  { studentId: 1, studentName: 'Aarav Patel', department: 'CSE', marks: 88 },
  { studentId: 2, studentName: 'Diya Nair', department: 'ECE', marks: 93 },
]

// Demonstrate Buffer
const banner = Buffer.from('Wipro Day 21 Node.js HTTP Student Server')
console.log(banner.toString(), '(bytes:', banner.length, ')')

const server = http.createServer((req, res) => {
  // Demonstrate File System stream append
  const stream = fs.createWriteStream(logFile, { flags: 'a' })
  stream.write(`${new Date().toISOString()} ${req.method} ${req.url}\n`)
  stream.end()

  res.setHeader('Access-Control-Allow-Origin', '*')
  res.setHeader('Content-Type', 'application/json')

  if (req.url === '/students' && req.method === 'GET') {
    res.writeHead(200)
    res.end(JSON.stringify(students))
  } else if (req.url.startsWith('/students/') && req.method === 'GET') {
    const id = Number(req.url.split('/')[2])
    const found = students.find((s) => s.studentId === id)
    res.writeHead(found ? 200 : 404)
    res.end(JSON.stringify(found || { message: 'Student not found' }))
  } else {
    res.writeHead(200)
    res.end(JSON.stringify({ message: 'Node.js Student JSON Server', endpoints: ['/students', '/students/1'] }))
  }
})

const PORT = 3005
server.listen(PORT, () => console.log(`Node.js server running at http://localhost:${PORT}/students`))
