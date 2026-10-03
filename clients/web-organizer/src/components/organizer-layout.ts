export const organizerLayoutClasses = {
  headerInner: "flex min-h-16 w-full items-center justify-between gap-4 px-4 sm:px-6 lg:px-8",
  frame: "flex w-full md:min-h-[calc(100vh-4rem)]",
  content: "min-w-0 w-full min-h-[calc(100vh-4rem)] flex-1 px-4 py-7 sm:px-6 lg:px-10",
} as const;

export function getOrganizerLayoutClasses() {
  return organizerLayoutClasses;
}
