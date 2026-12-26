"use client";

import { useState } from "react";
import Avatar from "@mui/material/Avatar";
import Box from "@mui/material/Box";
import Button from "@mui/material/Button";
import Divider from "@mui/material/Divider";
import IconButton from "@mui/material/IconButton";
import Menu from "@mui/material/Menu";
import MenuItem from "@mui/material/MenuItem";
import Skeleton from "@mui/material/Skeleton";
import Typography from "@mui/material/Typography";
import ListItemIcon from "@mui/material/ListItemIcon";
import LogoutIcon from "@mui/icons-material/Logout";
import PersonOutlinedIcon from "@mui/icons-material/PersonOutlined";
import AppLink from "@/components/Link";
import { ROUTES, USER_MENU_ITEMS } from "@/config/navigation";
import { useLogout } from "@/features/auth/hooks/use-auth-mutations";
import { useProfile } from "@/features/users/hooks/use-profile";
import type { UserProfileDto } from "@/features/users/types/user.types";

const USER_MENU_BUTTON_ID = "navbar-user-menu-button";

function getDisplayName(profile: UserProfileDto): string {
  return profile.name?.trim() || profile.username?.trim() || "کاربر بنجی";
}

export default function NavbarUserMenu() {
  const [anchorEl, setAnchorEl] = useState<HTMLElement | null>(null);
  const open = Boolean(anchorEl);
  const logout = useLogout();

  const { data: profile, isLoading } = useProfile({ enabled: true });

  const displayName = profile ? getDisplayName(profile) : "کاربر بنجی";
  const avatarUrl = profile?.avatarUrl ?? undefined;

  return (
    <>
      <IconButton
        id={USER_MENU_BUTTON_ID}
        onClick={(event) => setAnchorEl(event.currentTarget)}
        size="small"
        aria-label={`منوی کاربر ${displayName}`}
        aria-controls={open ? "navbar-user-menu" : undefined}
        aria-haspopup="true"
        aria-expanded={open}
      >
        {isLoading ? (
          <Skeleton variant="circular" width={32} height={32} />
        ) : (
          <Avatar
            src={avatarUrl}
            alt={displayName}
            sx={{ width: 32, height: 32 }}
          />
        )}
      </IconButton>

      <Menu
        id="navbar-user-menu"
        anchorEl={anchorEl}
        open={open}
        onClose={() => setAnchorEl(null)}
        slotProps={{
          list: {
            "aria-labelledby": USER_MENU_BUTTON_ID,
          },
        }}
      >
        <Box sx={{ px: 2, py: 1 }}>
          <Typography variant="subtitle2" noWrap>
            {displayName}
          </Typography>
          {profile?.username ? (
            <Typography variant="caption" color="text.secondary" noWrap>
              @{profile.username}
            </Typography>
          ) : null}
        </Box>
        <Divider />
        {USER_MENU_ITEMS.map((item) => (
          <MenuItem
            key={item.href}
            component={AppLink}
            href={item.href}
            onClick={() => setAnchorEl(null)}
          >
            <ListItemIcon>
              <PersonOutlinedIcon fontSize="small" />
            </ListItemIcon>
            {item.label}
          </MenuItem>
        ))}
        <Divider />
        <MenuItem
          onClick={() => {
            setAnchorEl(null);
            logout.mutate();
          }}
          disabled={logout.isPending}
        >
          <ListItemIcon>
            <LogoutIcon fontSize="small" />
          </ListItemIcon>
          خروج
        </MenuItem>
      </Menu>
    </>
  );
}

export function NavbarLoginButton() {
  return (
    <Button component={AppLink} href={ROUTES.login} variant="contained" size="small">
      ورود / ثبت‌نام
    </Button>
  );
}
