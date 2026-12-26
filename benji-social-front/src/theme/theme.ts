"use client";

import { createTheme } from "@mui/material/styles";

const FONT_FAMILY = "var(--font-vazirmatn), Tahoma, Arial, sans-serif";

const theme = createTheme({
  direction: "rtl",
  palette: {
    mode: "light",
  },
  typography: {
    fontFamily: FONT_FAMILY,
  },
  shape: {
    borderRadius: 8,
  },
  components: {
    MuiCssBaseline: {
      styleOverrides: {
        body: {
          overflowY: "scroll",
        },
      },
    },
    MuiAppBar: {
      defaultProps: {
        position: "sticky",
        elevation: 0,
        color: "inherit",
      },
      styleOverrides: {
        root: ({ theme }) => ({
          backgroundColor: theme.palette.background.paper,
          borderBottom: `1px solid ${theme.palette.divider}`,
        }),
      },
    },
    MuiButton: {
      defaultProps: {
        disableElevation: true,
      },
      styleOverrides: {
        root: {
          textTransform: "none",
        },
      },
    },
    MuiToolbar: {
      styleOverrides: {
        root: {
          gap: 8,
        },
      },
    },
  },
});

export default theme;
