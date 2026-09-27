export interface PaginationHeaders {
  page: number;
  pageSize: number;
  hasNext: boolean;
}

export interface PaginatedResult<T> {
  data: T[];
  pagination: PaginationHeaders;
}

export interface PaginationParams {
  page?: number;
  size?: number;
}
