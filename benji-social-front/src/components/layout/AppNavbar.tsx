"use client";

import { useState } from "react";
import AppBar from "@mui/material/AppBar";
import Box from "@mui/material/Box";
import IconButton from "@mui/material/IconButton";
import Toolbar from "@mui/material/Toolbar";
import MenuIcon from "@mui/icons-material/Menu";
import ErrorBoundary from "@/components/common/ErrorBoundary";
import {
  AUTHENTICATED_NAV_ITEMS,
  PUBLIC_NAV_ITEMS,
} from "@/config/navigation";
import { useAuth } from "@/features/auth/hooks/use-auth";
import NavbarDrawer from "./NavbarDrawer";
import NavbarLinks from "./NavbarLinks";
import NavbarLogo from "./NavbarLogo";
import NavbarNotifications from "./NavbarNotifications";
import NavbarUserMenu, { NavbarLoginButton } from "./NavbarUserMenu";

function NavbarAccountSection() {
  const { status } = useAuth();

  if (status === "loading") {
    return null;
  }

  if (status === "anonymous") {
    return (
      <Box sx={{ display: { xs: "none", sm: "block" } }}>
        <NavbarLoginButton />
      </Box>
    );
  }

  return (
    <>
      <NavbarNotifications />
      <NavbarUserMenu />
    </>
  );
}

function NavbarAuthLinks() {
  const { status } = useAuth();

  if (status !== "authenticated") {
    return null;
  }

  return (
    <Box sx={{ display: { xs: "none", md: "flex" }, alignItems: "center" }}>
      <NavbarLinks items={AUTHENTICATED_NAV_ITEMS} />
    </Box>
  );
}

function NavbarAnonymousFallback() {
  return (
    <>
      <NavbarLinks items={PUBLIC_NAV_ITEMS} />
      <Box sx={{ display: { xs: "none", sm: "block" } }}>
        <NavbarLoginButton />
      </Box>
    </>
  );
}

export default function AppNavbar() {
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);

  return (
    <AppBar component="header">
      <Toolbar sx={{ maxWidth: 1200, width: "100%", mx: "auto" }}>
        <NavbarLogo size={40} />

        <Box
          sx={{
            display: { xs: "none", md: "flex" },
            alignItems: "center",
            flexGrow: 1,
            marginInlineStart: 2,
          }}
        >
          <ErrorBoundary fallback={<NavbarAnonymousFallback />}>
            <NavbarLinks items={PUBLIC_NAV_ITEMS} />
            <NavbarAuthLinks />
          </ErrorBoundary>
        </Box>

        <Box sx={{ flexGrow: 1, display: { xs: "block", md: "none" } }} />

        <Box
          sx={{
            display: "flex",
            alignItems: "center",
            gap: 0.5,
            marginInlineStart: { xs: 0, md: 2 },
          }}
        >
          <ErrorBoundary
            fallback={
              <Box sx={{ display: { xs: "none", sm: "block" } }}>
                <NavbarLoginButton />
              </Box>
            }
          >
            <NavbarAccountSection />
          </ErrorBoundary>

          <IconButton
            color="inherit"
            aria-label="باز کردن منو"
            aria-controls="navbar-mobile-drawer"
            aria-expanded={mobileMenuOpen}
            aria-haspopup="dialog"
            data-navbar-menu-trigger
            onClick={() => setMobileMenuOpen(true)}
            sx={{ display: { xs: "inline-flex", md: "none" } }}
          >
            <MenuIcon />
          </IconButton>
        </Box>
      </Toolbar>

      <NavbarDrawer
        open={mobileMenuOpen}
        onClose={() => setMobileMenuOpen(false)}
      />
    </AppBar>
  );
}
