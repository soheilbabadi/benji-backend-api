import Box from "@mui/material/Box";
import AppNavbar from "./AppNavbar";
import AppFooter from "./AppFooter";
import SkipLink from "./SkipLink";

export default function AppShell({ children }: { children: React.ReactNode }) {
  return (
    <Box sx={{ display: "flex", flexDirection: "column", minHeight: "100vh" }}>
      <SkipLink />
      <AppNavbar />
      <Box
        component="main"
        id="main-content"
        tabIndex={-1}
        sx={{
          flexGrow: 1,
          width: "100%",
          maxWidth: 1200,
          mx: "auto",
          px: { xs: 2, sm: 3 },
          py: 3,
          outline: 0,
        }}
      >
        {children}
      </Box>
      <AppFooter />
    </Box>
  );
}
