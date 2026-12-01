import { api, toApiError } from './client';
import type {
  AdminLoginRequest,
  School,
  SchoolDTO,
  TeacherDTO,
  SubjectDTO,
  RoomDTO,
  ClassDTO,
  SectionDTO,
  DayDTO,
  PeriodDTO,
  TeachingAssignmentDTO,
  TeacherUnavailabilityDTO,
  TimetableDTO,
  TimetableGridCell,
  DashboardAnalyticsDTO,
  ConflictReport,
  SubstituteSuggestion,
  TeacherWorkloadDTO,
  ClassSubjectOfferingDTO,
  TimetableGenerationRequest,
} from './types';

export async function adminLogin(payload: AdminLoginRequest): Promise<string> {
  try {
    const res = await api.post<string>('/api/auth/login', payload);
    return res.data;
  } catch (e) {
    throw toApiError(e);
  }
}

export async function listSchools(): Promise<School[]> {
  try {
    const res = await api.get<School[]>('/api/schools');
    return res.data;
  } catch (e) {
    throw toApiError(e);
  }
}

export async function createSchool(payload: SchoolDTO): Promise<School> {
  try {
    const res = await api.post<School>('/api/schools', payload);
    return res.data;
  } catch (e) {
    throw toApiError(e);
  }
}

export async function updateSchool(id: number, payload: SchoolDTO): Promise<School> {
  try {
    const res = await api.put<School>(`/api/schools/${id}`, payload);
    return res.data;
  } catch (e) {
    throw toApiError(e);
  }
}

export async function deleteSchool(id: number): Promise<void> {
  try {
    await api.delete(`/api/schools/${id}`);
  } catch (e) {
    throw toApiError(e);
  }
}

export async function listTeachers(schoolId: number): Promise<TeacherDTO[]> {
  try {
    const res = await api.get<TeacherDTO[]>(`/api/teachers/school/${schoolId}`);
    return res.data;
  } catch (e) {
    throw toApiError(e);
  }
}

export async function createTeacher(payload: TeacherDTO): Promise<TeacherDTO> {
  try {
    const res = await api.post<TeacherDTO>('/api/teachers', payload);
    return res.data;
  } catch (e) {
    throw toApiError(e);
  }
}

export async function updateTeacher(id: number, payload: TeacherDTO): Promise<TeacherDTO> {
  try {
    const res = await api.put<TeacherDTO>(`/api/teachers/${id}`, payload);
    return res.data;
  } catch (e) {
    throw toApiError(e);
  }
}

export async function deleteTeacher(id: number): Promise<void> {
  try {
    await api.delete(`/api/teachers/${id}`);
  } catch (e) {
    throw toApiError(e);
  }
}

export async function assignTeacherSubject(params: {
  teacherId: number;
  subjectId: number;
}): Promise<void> {
  try {
    await api.post('/api/teacher-subjects/assign', null, { params });
  } catch (e) {
    throw toApiError(e);
  }
}

export async function listSubjects(schoolId: number): Promise<SubjectDTO[]> {
  try {
    const res = await api.get<SubjectDTO[]>(`/api/subjects/school/${schoolId}`);
    return res.data;
  } catch (e) {
    throw toApiError(e);
  }
}

export async function createSubject(payload: SubjectDTO): Promise<SubjectDTO> {
  try {
    const res = await api.post<SubjectDTO>('/api/subjects', payload);
    return res.data;
  } catch (e) {
    throw toApiError(e);
  }
}

export async function updateSubject(id: number, payload: SubjectDTO): Promise<SubjectDTO> {
  try {
    const res = await api.put<SubjectDTO>(`/api/subjects/${id}`, payload);
    return res.data;
  } catch (e) {
    throw toApiError(e);
  }
}

export async function deleteSubject(id: number): Promise<void> {
  try {
    await api.delete(`/api/subjects/${id}`);
  } catch (e) {
    throw toApiError(e);
  }
}

export async function listRooms(schoolId: number): Promise<RoomDTO[]> {
  try {
    const res = await api.get<RoomDTO[]>(`/api/rooms/school/${schoolId}`);
    return res.data;
  } catch (e) {
    throw toApiError(e);
  }
}

export async function createRoom(payload: RoomDTO): Promise<RoomDTO> {
  try {
    const res = await api.post<RoomDTO>('/api/rooms', payload);
    return res.data;
  } catch (e) {
    throw toApiError(e);
  }
}

export async function updateRoom(id: number, payload: RoomDTO): Promise<RoomDTO> {
  try {
    const res = await api.put<RoomDTO>(`/api/rooms/${id}`, payload);
    return res.data;
  } catch (e) {
    throw toApiError(e);
  }
}

export async function deleteRoom(id: number): Promise<void> {
  try {
    await api.delete(`/api/rooms/${id}`);
  } catch (e) {
    throw toApiError(e);
  }
}

export async function listClasses(schoolId: number): Promise<ClassDTO[]> {
  try {
    const res = await api.get<ClassDTO[]>(`/api/classes/school/${schoolId}`);
    return res.data;
  } catch (e) {
    throw toApiError(e);
  }
}

export async function createClass(payload: ClassDTO): Promise<ClassDTO> {
  try {
    const res = await api.post<ClassDTO>('/api/classes', payload);
    return res.data;
  } catch (e) {
    throw toApiError(e);
  }
}

export async function updateClass(id: number, payload: ClassDTO): Promise<ClassDTO> {
  try {
    const res = await api.put<ClassDTO>(`/api/classes/${id}`, payload);
    return res.data;
  } catch (e) {
    throw toApiError(e);
  }
}

export async function deleteClass(id: number): Promise<void> {
  try {
    await api.delete(`/api/classes/${id}`);
  } catch (e) {
    throw toApiError(e);
  }
}

export async function listSections(classId: number): Promise<SectionDTO[]> {
  try {
    const res = await api.get<SectionDTO[]>(`/api/sections/class/${classId}`);
    return res.data;
  } catch (e) {
    throw toApiError(e);
  }
}

export async function createSection(payload: SectionDTO): Promise<SectionDTO> {
  try {
    const res = await api.post<SectionDTO>('/api/sections', payload);
    return res.data;
  } catch (e) {
    throw toApiError(e);
  }
}

export async function updateSection(id: number, payload: SectionDTO): Promise<SectionDTO> {
  try {
    const res = await api.put<SectionDTO>(`/api/sections/${id}`, payload);
    return res.data;
  } catch (e) {
    throw toApiError(e);
  }
}

export async function deleteSection(id: number): Promise<void> {
  try {
    await api.delete(`/api/sections/${id}`);
  } catch (e) {
    throw toApiError(e);
  }
}

export async function listDays(schoolId: number): Promise<DayDTO[]> {
  try {
    const res = await api.get<DayDTO[]>(`/api/days/school/${schoolId}`);
    return res.data;
  } catch (e) {
    throw toApiError(e);
  }
}

export async function createDay(payload: DayDTO): Promise<DayDTO> {
  try {
    const res = await api.post<DayDTO>('/api/days', payload);
    return res.data;
  } catch (e) {
    throw toApiError(e);
  }
}

export async function updateDay(id: number, payload: DayDTO): Promise<DayDTO> {
  try {
    const res = await api.put<DayDTO>(`/api/days/${id}`, payload);
    return res.data;
  } catch (e) {
    throw toApiError(e);
  }
}

export async function deleteDay(id: number): Promise<void> {
  try {
    await api.delete(`/api/days/${id}`);
  } catch (e) {
    throw toApiError(e);
  }
}

export async function listPeriods(schoolId: number): Promise<PeriodDTO[]> {
  try {
    const res = await api.get<PeriodDTO[]>(`/api/periods/school/${schoolId}`);
    return res.data;
  } catch (e) {
    throw toApiError(e);
  }
}

export async function createPeriod(payload: PeriodDTO): Promise<PeriodDTO> {
  try {
    const res = await api.post<PeriodDTO>('/api/periods', payload);
    return res.data;
  } catch (e) {
    throw toApiError(e);
  }
}

export async function updatePeriod(id: number, payload: PeriodDTO): Promise<PeriodDTO> {
  try {
    const res = await api.put<PeriodDTO>(`/api/periods/${id}`, payload);
    return res.data;
  } catch (e) {
    throw toApiError(e);
  }
}

export async function deletePeriod(id: number): Promise<void> {
  try {
    await api.delete(`/api/periods/${id}`);
  } catch (e) {
    throw toApiError(e);
  }
}

export async function listClassSubjects(classId: number): Promise<ClassSubjectOfferingDTO[]> {
  try {
    const res = await api.get<ClassSubjectOfferingDTO[]>(`/api/class-subjects/class/${classId}`);
    return res.data;
  } catch (e) {
    throw toApiError(e);
  }
}

export async function addClassSubject(
  payload: ClassSubjectOfferingDTO,
): Promise<ClassSubjectOfferingDTO> {
  try {
    const res = await api.post<ClassSubjectOfferingDTO>('/api/class-subjects', payload);
    return res.data;
  } catch (e) {
    throw toApiError(e);
  }
}

export async function applyClassSubjectTemplate(
  classId: number,
): Promise<ClassSubjectOfferingDTO[]> {
  try {
    const res = await api.post<ClassSubjectOfferingDTO[]>(
      `/api/class-subjects/apply-template/${classId}`,
    );
    return res.data;
  } catch (e) {
    throw toApiError(e);
  }
}

export async function deleteClassSubject(id: number): Promise<void> {
  try {
    await api.delete(`/api/class-subjects/${id}`);
  } catch (e) {
    throw toApiError(e);
  }
}

export async function listAssignments(schoolId: number): Promise<TeachingAssignmentDTO[]> {
  try {
    const res = await api.get<TeachingAssignmentDTO[]>(
      `/api/assignments/school/${schoolId}`,
    );
    return res.data;
  } catch (e) {
    throw toApiError(e);
  }
}

export async function createAssignment(
  payload: TeachingAssignmentDTO,
): Promise<TeachingAssignmentDTO> {
  try {
    const res = await api.post<TeachingAssignmentDTO>('/api/assignments', payload);
    return res.data;
  } catch (e) {
    throw toApiError(e);
  }
}

export async function updateAssignment(
  id: number,
  payload: TeachingAssignmentDTO,
): Promise<TeachingAssignmentDTO> {
  try {
    const res = await api.put<TeachingAssignmentDTO>(`/api/assignments/${id}`, payload);
    return res.data;
  } catch (e) {
    throw toApiError(e);
  }
}

export async function deleteAssignment(id: number): Promise<void> {
  try {
    await api.delete(`/api/assignments/${id}`);
  } catch (e) {
    throw toApiError(e);
  }
}

export async function listUnavailability(teacherId: number): Promise<TeacherUnavailabilityDTO[]> {
  try {
    const res = await api.get<TeacherUnavailabilityDTO[]>(
      `/api/teacher-unavailability/teacher/${teacherId}`,
    );
    return res.data;
  } catch (e) {
    throw toApiError(e);
  }
}

export async function createUnavailability(
  payload: TeacherUnavailabilityDTO,
): Promise<TeacherUnavailabilityDTO> {
  try {
    const res = await api.post<TeacherUnavailabilityDTO>(
      '/api/teacher-unavailability',
      payload,
    );
    return res.data;
  } catch (e) {
    throw toApiError(e);
  }
}

export async function updateUnavailability(
  id: number,
  payload: TeacherUnavailabilityDTO,
): Promise<TeacherUnavailabilityDTO> {
  try {
    const res = await api.put<TeacherUnavailabilityDTO>(
      `/api/teacher-unavailability/${id}`,
      payload,
    );
    return res.data;
  } catch (e) {
    throw toApiError(e);
  }
}

export async function deleteUnavailability(id: number): Promise<void> {
  try {
    await api.delete(`/api/teacher-unavailability/${id}`);
  } catch (e) {
    throw toApiError(e);
  }
}

export async function listTimetables(schoolId: number): Promise<TimetableDTO[]> {
  try {
    const res = await api.get<TimetableDTO[]>(`/api/timetables/school/${schoolId}`);
    return res.data;
  } catch (e) {
    throw toApiError(e);
  }
}

export async function createTimetable(payload: TimetableDTO): Promise<TimetableDTO> {
  try {
    const res = await api.post<TimetableDTO>('/api/timetables', payload);
    return res.data;
  } catch (e) {
    throw toApiError(e);
  }
}

export async function generateTimetableForSchool(
  schoolId: number,
  options?: TimetableGenerationRequest,
): Promise<unknown> {
  try {
    const res = await api.post(`/api/timetable-generator/generate/${schoolId}`, options ?? {}, {
      timeout: 900_000,
    });
    return res.data;
  } catch (e) {
    throw toApiError(e);
  }
}

export type GridMap = Record<string, Record<string, TimetableGridCell>>;

export type SchoolDayGridMap = Record<string, Record<string, TimetableGridCell[]>>;

export async function getSchoolGrid(schoolId: number): Promise<SchoolDayGridMap> {
  try {
    const res = await api.get<SchoolDayGridMap>(`/api/timetable/school/${schoolId}`);
    return res.data;
  } catch (e) {
    throw toApiError(e);
  }
}

export async function getClassGrid(classId: number, sectionId: number): Promise<GridMap> {
  try {
    const res = await api.get<GridMap>(
      `/api/timetable/class/${classId}/section/${sectionId}`,
    );
    return res.data;
  } catch (e) {
    throw toApiError(e);
  }
}

export async function getTeacherGrid(teacherId: number): Promise<GridMap> {
  try {
    const res = await api.get<GridMap>(`/api/timetable/teacher/${teacherId}`);
    return res.data;
  } catch (e) {
    throw toApiError(e);
  }
}

export async function getRoomGrid(roomId: number): Promise<GridMap> {
  try {
    const res = await api.get<GridMap>(`/api/timetable/room/${roomId}`);
    return res.data;
  } catch (e) {
    throw toApiError(e);
  }
}

export async function exportExcel(schoolId: number): Promise<Blob> {
  try {
    const res = await api.get(`/api/timetable/export/excel`, {
      params: { schoolId },
      responseType: 'blob',
    });
    return res.data as Blob;
  } catch (e) {
    throw toApiError(e);
  }
}

export async function exportClassExcel(
  schoolId: number,
  classId: number,
  sectionId: number,
): Promise<Blob> {
  try {
    const res = await api.get(`/api/timetable/export/excel/class`, {
      params: { schoolId, classId, sectionId },
      responseType: 'blob',
    });
    return res.data as Blob;
  } catch (e) {
    throw toApiError(e);
  }
}

export async function exportTeacherExcel(
  schoolId: number,
  teacherId: number,
): Promise<Blob> {
  try {
    const res = await api.get(`/api/timetable/export/excel/teacher`, {
      params: { schoolId, teacherId },
      responseType: 'blob',
    });
    return res.data as Blob;
  } catch (e) {
    throw toApiError(e);
  }
}

export async function getConflicts(timetableId: number): Promise<ConflictReport[]> {
  try {
    const res = await api.get<ConflictReport[]>('/api/timetable/conflicts', {
      params: { timetableId },
    });
    return res.data;
  } catch (e) {
    throw toApiError(e);
  }
}

export async function getAnalytics(schoolId: number): Promise<DashboardAnalyticsDTO[]> {
  try {
    const res = await api.get<DashboardAnalyticsDTO[]>(`/api/dashboard/school/${schoolId}`);
    return res.data;
  } catch (e) {
    throw toApiError(e);
  }
}

export async function getWorkload(schoolId: number): Promise<TeacherWorkloadDTO[]> {
  try {
    const res = await api.get<TeacherWorkloadDTO[]>(`/api/workload/school/${schoolId}`);
    return res.data;
  } catch (e) {
    throw toApiError(e);
  }
}

export async function getSubstituteSuggestions(params: {
  schoolId: number;
  day: number;
  period: number;
  subjectId: number;
}): Promise<SubstituteSuggestion[]> {
  try {
    const res = await api.get<SubstituteSuggestion[]>(`/api/substitute/suggestions`, {
      params,
    });
    return res.data;
  } catch (e) {
    throw toApiError(e);
  }
}

