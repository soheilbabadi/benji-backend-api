"use client";

import { usePathname } from "next/navigation";
import Tabs from "@mui/material/Tabs";
import Tab from "@mui/material/Tab";
import Box from "@mui/material/Box";
import Typography from "@mui/material/Typography";
import AppLink from "@/components/Link";
import { ROUTES } from "@/config/navigation";

const TABS = [
  { label: "مقالات", href: ROUTES.blogAdmin },
  { label: "دیدگاه‌ها", href: `${ROUTES.blogAdmin}/comments` },
  { label: "مدیریت محتوا", href: `${ROUTES.blogAdmin}/moderation` },
];

export default function BlogAdminLayout({
  children,
}: Readonly<{ children: React.ReactNode }>) {
  const pathname = usePathname();

  const activeIndex = TABS.reduce(
    (acc, tab, index) => (pathname.startsWith(tab.href) ? index : acc),
    -1,
  );

  return (
    <Box>
      <Typography variant="h4" component="h1" sx={{ fontWeight: 700, mb: 2 }}>
        مدیریت وبلاگ
      </Typography>
      <Tabs
        value={activeIndex}
        sx={{ mb: 3, borderBottom: 1, borderColor: "divider" }}
        aria-label="بخش‌های مدیریت وبلاگ"
      >
        {TABS.map((tab) => (
          <Tab
            key={tab.href}
            label={tab.label}
            component={AppLink}
            href={tab.href}
          />
        ))}
      </Tabs>
      {children}
    </Box>
  );
}