export type AdminLoginRequest = {
  username: string;
  password: string;
};

export type SchoolDTO = {
  id?: number;
  schoolName: string;
  email: string;
};

export type School = {
  id: number;
  schoolName: string;
  email: string;
};

export type TeacherDTO = {
  id?: number;
  schoolId: number;
  firstName: string;
  lastName: string;
  education?: string | null;
  weeklyWorkHours?: number | null;
  qualificationLevel?: string | null;
   classTeacherOfClassId?: number | null;
   classTeacherOfSectionId?: number | null;
  primarySubject?: string | null;
  secondarySubject?: string | null;
};

export type RoomDTO = { id?: number; schoolId: number; name: string; capacity?: number | null; type?: string | null };

export type ClassDTO = { id?: number; schoolId: number; name: string; gradeLevel?: number | null };

export type SubjectDTO = {
  id?: number;
  schoolId: number;
  name: string;
  type?: string | null;
  category?: string | null;
  periodsPerWeek?: number | null;
};

export type ClassSubjectOfferingDTO = {
  id?: number;
  schoolId: number;
  classId: number;
  subjectId: number;
  periodsPerWeek?: number | null;
  subjectName?: string | null;
  subjectCategory?: string | null;
};

export type TimetableGenerationRequest = {
  excludeRoomConstraints?: boolean;
  classId?: number | null;
  sectionId?: number | null;
};

export type SectionDTO = { id?: number; classId: number; name: string };

export type DayDTO = {
  id?: number;
  schoolId: number;
  name: string;
  orderIndex: number;
  workingDay: boolean;
  periodsPerDay?: number | null;
};

export type PeriodDTO = {
  id?: number;
  schoolId: number;
  name: string;
  startTime: string;
  endTime: string;
  orderIndex: number;
  breakPeriod: boolean;
};

export type TeachingAssignmentDTO = {
  id?: number;
  schoolId: number;
  classId: number;
  sectionId: number;
  subjectId: number;
  teacherId: number;
  periodsPerWeek: number;
  labRequired: boolean;
  className?: string | null;
  sectionName?: string | null;
  subjectName?: string | null;
  teacherName?: string | null;
};

export type TeacherUnavailabilityDTO = {
  id?: number;
  schoolId: number;
  teacherId: number;
  dayId: number;
  periodId: number;
};

export type TimetableDTO = {
  id?: number;
  schoolId: number;
  classId: number;
  sectionId: number;
  academicYear: string;
  generated?: boolean | null;
};

export type TimetableGridCell = {
  classId: number;
  className: string;
  sectionId: number;
  sectionName: string;
  subjectId: number;
  subjectName: string;
  teacherId: number;
  teacherName: string;
  roomId: number;
  roomName: string;
};

export type DashboardAnalyticsDTO = {
  teacherId: number;
  teacherName?: string | null;
  subjectId: number;
  subjectName?: string | null;
  classId: number;
  className?: string | null;
  sectionId: number;
  sectionName?: string | null;
  weeklyPeriods: number;
  scheduledPeriods: number;
  remainingPeriods: number;
  utilizationPercentage: number;
};

export type TeacherWorkloadDTO = {
  teacherId: number;
  teacherName?: string | null;
  subjectId: number;
  subjectName?: string | null;
  classId: number;
  className?: string | null;
  sectionId: number;
  sectionName?: string | null;
  weeklyPeriods: number;
  scheduledPeriods: number;
  remainingPeriods: number;
};

export type ConstraintViolation = {
  constraint: string;
  message: string;
};

export type ConflictReport = {
  classId: number;
  className?: string | null;
  sectionId: number;
  sectionName?: string | null;
  subjectId: number;
  subjectName?: string | null;
  violations: ConstraintViolation[];
};

export type SubstituteSuggestion = {
  teacherId: number;
  teacherName: string;
  score: number;
};

