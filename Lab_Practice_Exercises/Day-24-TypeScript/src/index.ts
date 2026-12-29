// Wipro TalentNext Day 24 – TypeScript Fundamentals

// 1. Variables & Data Types
const collegeName: string = 'KL University';
const batchYear: number = 2026;
const isActive: boolean = true;
const subjects: string[] = ['Java', 'Spring Boot', 'React', 'Angular'];

console.log(`College: ${collegeName} | Batch: ${batchYear} | Active: ${isActive}`);
console.log('Subjects:', subjects.join(', '));

// 2. Functions, Conditions & Loops
function calculateGrade(marks: number): string {
  if (marks >= 90) return 'A+';
  if (marks >= 75) return 'A';
  if (marks >= 60) return 'B';
  if (marks >= 40) return 'Pass';
  return 'Fail';
}

// 3. Interface
interface Reportable {
  getSummary(): string;
}

// 4. Base Class (for Inheritance)
class Person {
  constructor(
    public name: string,
    public email: string
  ) {}

  greet(): string {
    return `Hello, I am ${this.name} (${this.email})`;
  }
}

// 5. Subclass extending Person & implementing Reportable
class Student extends Person implements Reportable {
  constructor(
    public studentId: number,
    name: string,
    email: string,
    public department: string,
    public marks: number
  ) {
    super(name, email);
  }

  getGrade(): string {
    return calculateGrade(this.marks);
  }

  getSummary(): string {
    return `[#${this.studentId}] ${this.name} | ${this.department} | Marks: ${this.marks} | Grade: ${this.getGrade()}`;
  }
}

// 6. Array of Student objects + Loop
const students: Student[] = [
  new Student(1, 'Aarav Patel', 'aarav@college.edu', 'CSE', 88),
  new Student(2, 'Diya Nair', 'diya@college.edu', 'ECE', 94),
  new Student(3, 'Rohan Kulkarni', 'rohan@college.edu', 'IT', 72),
  new Student(4, 'Meera Iyer', 'meera@college.edu', 'CSE', 38),
];

console.log('\n--- Student Details ---');
for (const student of students) {
  console.log(student.getSummary());
}

const topScorers = students.filter((s) => s.marks >= 80);
console.log(`\nTop Scorers (>=80): ${topScorers.map((s) => s.name).join(', ')}`);
