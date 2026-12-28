/** The site's line icons. All are decoration: the text beside them, or the control's name, says what they mean. */
export const OrbitIcon = () => <svg aria-hidden="true" width="20" height="20" viewBox="0 0 20 20" fill="none" stroke="currentColor" strokeWidth="1.5">
  <circle cx="10" cy="10" r="4" /><ellipse cx="10" cy="10" rx="9" ry="3.5" />
</svg>;

export const SearchIcon = ({ size = 14 }: { size?: number }) => <svg aria-hidden="true" width={size} height={size} viewBox="0 0 18 18" fill="none" stroke="currentColor" strokeWidth="1.5">
  <circle cx="8" cy="8" r="5.5" /><path d="M12 12l4 4" />
</svg>;

export const ArrowIcon = ({ size = 14 }: { size?: number }) => <svg aria-hidden="true" width={size} height={size} viewBox="0 0 14 14" fill="none" stroke="currentColor" strokeWidth="1.5" className="shrink-0">
  <path d="M2 7h10M8 3l4 4-4 4" />
</svg>;
