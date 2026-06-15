export interface Resume {
  id: string;
  title: string;
  templateId: string;
  status: string;
  fullName?: string;
  email?: string;
  phone?: string;
  location?: string;
  linkedinUrl?: string;
  websiteUrl?: string;
  summary?: string;
  workExperience?: string;
  education?: string;
  skills?: string;
  certifications?: string;
  atsScore?: number;
  createdAt: string;
  updatedAt?: string;
}

export interface AtsAnalysis {
  id: string;
  atsScore: number;
  keywordMatchPercentage: number;
  matchedKeywords: string[];
  missingKeywords: string[];
  recommendations: string[];
  createdAt: string;
}

export interface QuestionSet {
  id: string;
  questionType: string;
  questions: any[];
  createdAt: string;
}

export interface CoverLetter {
  id: string;
  content: string;
  companyName: string;
  tone?: string;
  createdAt: string;
}

export interface LinkedinOptimization {
  id: string;
  headline: string;
  aboutSection: string;
  recommendedSkills: string[];
  createdAt: string;
}
