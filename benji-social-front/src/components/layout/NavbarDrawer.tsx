"use client";

import { useEffect } from "react";
import { usePathname } from "next/navigation";
import Avatar from "@mui/material/Avatar";
import Box from "@mui/material/Box";
import Button from "@mui/material/Button";
import Divider from "@mui/material/Divider";
import Drawer from "@mui/material/Drawer";
import IconButton from "@mui/material/IconButton";
import List from "@mui/material/List";
import ListItem from "@mui/material/ListItem";
import ListItemButton from "@mui/material/ListItemButton";
import ListItemIcon from "@mui/material/ListItemIcon";
import ListItemText from "@mui/material/ListItemText";
import ListSubheader from "@mui/material/ListSubheader";
import Typography from "@mui/material/Typography";
import ArticleOutlinedIcon from "@mui/icons-material/ArticleOutlined";
import CloseIcon from "@mui/icons-material/Close";
import ContactPageOutlinedIcon from "@mui/icons-material/ContactPageOutlined";
import ForumOutlinedIcon from "@mui/icons-material/ForumOutlined";
import HomeOutlinedIcon from "@mui/icons-material/HomeOutlined";
import InfoOutlinedIcon from "@mui/icons-material/InfoOutlined";
import ListAltOutlinedIcon from "@mui/icons-material/ListAltOutlined";
import LocationSearchingOutlinedIcon from "@mui/icons-material/LocationSearchingOutlined";
import LogoutIcon from "@mui/icons-material/Logout";
import PersonOutlinedIcon from "@mui/icons-material/PersonOutlined";
import PetsOutlinedIcon from "@mui/icons-material/PetsOutlined";
import AppLink from "@/components/Link";
import {
  AUTHENTICATED_NAV_ITEMS,
  FOOTER_NAV_ITEMS,
  isRouteActive,
  PUBLIC_NAV_ITEMS,
  ROUTES,
  USER_MENU_ITEMS,
  type NavItem,
} from "@/config/navigation";
import { useAuth } from "@/features/auth/hooks/use-auth";
import { useLogout } from "@/features/auth/hooks/use-auth-mutations";
import { useProfile } from "@/features/users/hooks/use-profile";
import type { UserProfileDto } from "@/features/users/types/user.types";

const DRAWER_WIDTH = "min(80vw, 320px)";
const DRAWER_ID = "navbar-mobile-drawer";

const ITEM_ICONS: Record<string, React.ReactNode> = {
  [ROUTES.home]: <HomeOutlinedIcon />,
  [ROUTES.lostFound]: <LocationSearchingOutlinedIcon />,
  [ROUTES.blog]: <ArticleOutlinedIcon />,
  [ROUTES.about]: <InfoOutlinedIcon />,
  [ROUTES.contact]: <ContactPageOutlinedIcon />,
  [ROUTES.pets]: <PetsOutlinedIcon />,
  [ROUTES.consultations]: <ForumOutlinedIcon />,
  [ROUTES.profile]: <PersonOutlinedIcon />,
  [ROUTES.myAds]: <ListAltOutlinedIcon />,
};

interface NavbarDrawerProps {
  open: boolean;
  onClose: () => void;
}

function DrawerLink({
  item,
  onNavigate,
}: {
  item: NavItem;
  onNavigate: () => void;
}) {
  const pathname = usePathname();
  const active = isRouteActive(pathname, item.href);

  return (
    <ListItem disablePadding>
      <ListItemButton
        component={AppLink}
        href={item.href}
        selected={active}
        aria-current={active ? "page" : undefined}
        onClick={onNavigate}
        sx={{
          "&.Mui-selected": {
            color: "primary.main",
            fontWeight: 700,
          },
        }}
      >
        <ListItemIcon sx={{ color: active ? "primary.main" : "text.secondary" }}>
          {ITEM_ICONS[item.href]}
        </ListItemIcon>
        <ListItemText
          primary={item.label}
          slotProps={{
            primary: {
              sx: { fontWeight: active ? 700 : 500 },
            },
          }}
        />
      </ListItemButton>
    </ListItem>
  );
}

function getDisplayName(profile: UserProfileDto | undefined): string {
  return profile?.name?.trim() || profile?.username?.trim() || "کاربر بنجی";
}

export default function NavbarDrawer({ open, onClose }: NavbarDrawerProps) {
  const pathname = usePathname();
  const { status } = useAuth();
  const logout = useLogout();
  const isAuthenticated = status === "authenticated";
  const { data: profile } = useProfile({ enabled: isAuthenticated });

  useEffect(() => {
    if (open) {
      onClose();
    }
    // Close the drawer whenever the route changes.
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [pathname]);

  const displayName = getDisplayName(profile);

  return (
    <Drawer
      variant="temporary"
      // Emotion's RTL stylis plugin mirrors physical left/right values, so
      // anchor="left" is the physical right edge in this RTL application.
      anchor="left"
      open={open}
      onClose={onClose}
      slotProps={{
        paper: {
          id: DRAWER_ID,
          sx: { width: DRAWER_WIDTH, boxSizing: "border-box" },
        },
        transition: {
          onExited: () => {
            const trigger = document.querySelector<HTMLElement>(
              "[data-navbar-menu-trigger]",
            );
            if (trigger && document.activeElement === document.body) {
              trigger.focus();
            }
          },
        },
      }}
      ModalProps={{
        "aria-labelledby": "navbar-drawer-title",
        keepMounted: true,
      }}
    >
      <Box
        component="nav"
        aria-label="منوی موبایل"
        sx={{ display: "flex", flexDirection: "column", height: "100%" }}
      >
        <Box
          sx={{
            display: "flex",
            alignItems: "center",
            justifyContent: "space-between",
            px: 2,
            py: 1.5,
          }}
        >
          <Typography
            id="navbar-drawer-title"
            variant="subtitle1"
            sx={{ fontWeight: 700 }}
          >
            منو
          </Typography>
          <IconButton aria-label="بستن منو" onClick={onClose} edge="end">
            <CloseIcon />
          </IconButton>
        </Box>
        <Divider />

        <List
          subheader={
            <ListSubheader component="div">دسترسی سریع</ListSubheader>
          }
        >
          {PUBLIC_NAV_ITEMS.map((item) => (
            <DrawerLink key={item.href} item={item} onNavigate={onClose} />
          ))}
          {FOOTER_NAV_ITEMS.filter(
            (item) => item.href === ROUTES.about || item.href === ROUTES.contact,
          ).map((item) => (
            <DrawerLink key={item.href} item={item} onNavigate={onClose} />
          ))}
          {isAuthenticated
            ? AUTHENTICATED_NAV_ITEMS.map((item) => (
                <DrawerLink key={item.href} item={item} onNavigate={onClose} />
              ))
            : null}
        </List>

        <Divider />

        {isAuthenticated ? (
          <>
            <List
              subheader={
                <ListSubheader component="div">حساب کاربری</ListSubheader>
              }
            >
              <ListItem>
                <Box
                  sx={{
                    display: "flex",
                    alignItems: "center",
                    gap: 1.5,
                    minWidth: 0,
                  }}
                >
                  <Avatar
                    src={profile?.avatarUrl ?? undefined}
                    alt={displayName}
                    sx={{ width: 40, height: 40 }}
                  />
                  <Box sx={{ minWidth: 0 }}>
                    <Typography variant="subtitle2" noWrap>
                      {displayName}
                    </Typography>
                    {profile?.username ? (
                      <Typography
                        variant="caption"
                        color="text.secondary"
                        noWrap
                      >
                        @{profile.username}
                      </Typography>
                    ) : null}
                  </Box>
                </Box>
              </ListItem>
              {USER_MENU_ITEMS.map((item) => (
                <DrawerLink key={item.href} item={item} onNavigate={onClose} />
              ))}
            </List>
            <Box sx={{ mt: "auto", p: 2 }}>
              <Button
                variant="outlined"
                color="error"
                fullWidth
                startIcon={<LogoutIcon />}
                loading={logout.isPending}
                onClick={() => {
                  onClose();
                  logout.mutate();
                }}
              >
                خروج
              </Button>
            </Box>
          </>
        ) : (
          <Box sx={{ p: 2 }}>
            <Button
              component={AppLink}
              href={ROUTES.login}
              variant="contained"
              fullWidth
              onClick={onClose}
            >
              ورود / ثبت‌نام
            </Button>
          </Box>
        )}
      </Box>
    </Drawer>
  );
}
