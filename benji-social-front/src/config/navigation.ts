export type NavItem = {
  href: string;
  label: string;
  requiresAuth?: boolean;
};

export const ROUTES = {
  home: "/",
  login: "/login",
  lostFound: "/lost-found",
  lostFoundDetail: (publicId: string) => `/lost-found/${publicId}`,
  blog: "/blog",
  about: "/about",
  contact: "/contact",
  dashboard: "/dashboard",
  pets: "/dashboard/pets",
  consultations: "/dashboard/consultations",
  notifications: "/dashboard/notifications",
  profile: "/dashboard/profile",
  myAds: "/dashboard/lost-found/my-ads",
  myAdDetail: (publicId: string) => `/dashboard/lost-found/my-ads/${publicId}`,
  blogAdmin: "/dashboard/blog",
  blogAdminNew: "/dashboard/blog/posts/new",
  blogAuthor: (authorId: string) => `/blog/author/${authorId}`,
} as const;

export const PUBLIC_NAV_ITEMS: readonly NavItem[] = [
  { href: ROUTES.home, label: "خانه" },
  { href: ROUTES.lostFound, label: "حیوانات گمشده" },
  { href: ROUTES.blog, label: "وبلاگ" },
];

export const AUTHENTICATED_NAV_ITEMS: readonly NavItem[] = [
  { href: ROUTES.pets, label: "حیوانات من", requiresAuth: true },
  { href: ROUTES.consultations, label: "مشاوره‌ها", requiresAuth: true },
  { href: ROUTES.blogAdmin, label: "مدیریت وبلاگ", requiresAuth: true },
];

export const USER_MENU_ITEMS: readonly NavItem[] = [
  { href: ROUTES.profile, label: "پروفایل من" },
  { href: ROUTES.myAds, label: "آگهی‌های من" },
  { href: ROUTES.blogAdmin, label: "مدیریت وبلاگ" },
];

export const FOOTER_NAV_ITEMS: readonly NavItem[] = [
  { href: ROUTES.home, label: "خانه" },
  { href: ROUTES.lostFound, label: "حیوانات گمشده" },
  { href: ROUTES.blog, label: "وبلاگ" },
  { href: ROUTES.about, label: "درباره ما" },
  { href: ROUTES.contact, label: "تماس با ما" },
];

export function isRouteActive(pathname: string, href: string): boolean {
  if (href === "/") {
    return pathname === "/";
  }
  return pathname === href || pathname.startsWith(`${href}/`);
}
