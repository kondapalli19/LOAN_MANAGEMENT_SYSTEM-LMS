export interface Page<T> {
    content: T[];
    totalElements: number;
    totalPages: number;
    size: number;
    number: number;
  }
  
  export interface ApiResponse<T> {
    data: T;
    status: string;
    message?: string;
    code?: string;
  }
  