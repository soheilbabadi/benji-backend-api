"use client";

import { usePathname } from "next/navigation";
import Button from "@mui/material/Button";
import Stack from "@mui/material/Stack";
import AppLink from "@/components/Link";
import { isRouteActive, type NavItem } from "@/config/navigation";

interface NavbarLinksProps {
  items: readonly NavItem[];
}

export default function NavbarLinks({ items }: NavbarLinksProps) {
  const pathname = usePathname();

  return (
    <Stack direction="row" spacing={0.5}>
      {items.map((item) => {
        const active = isRouteActive(pathname, item.href);
        return (
          <Button
            key={item.href}
            component={AppLink}
            href={item.href}
            color="inherit"
            aria-current={active ? "page" : undefined}
            sx={{
              color: active ? "primary.main" : "text.primary",
              fontWeight: active ? 700 : 500,
            }}
          >
            {item.label}
          </Button>
        );
      })}
    </Stack>
  );
}
