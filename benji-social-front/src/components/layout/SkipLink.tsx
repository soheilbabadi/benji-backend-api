"use client";

import Box from "@mui/material/Box";

export default function SkipLink() {
  return (
    <Box
      component="a"
      href="#main-content"
      sx={{
        position: "absolute",
        width: 1,
        height: 1,
        p: 0,
        m: -1,
        overflow: "hidden",
        clip: "rect(0 0 0 0)",
        whiteSpace: "nowrap",
        border: 0,
        "&:focus": {
          position: "fixed",
          top: 8,
          insetInlineStart: 8,
          width: "auto",
          height: "auto",
          m: 0,
          p: 1,
          clip: "auto",
          zIndex: (theme) => theme.zIndex.tooltip,
          bgcolor: "background.paper",
          color: "primary.main",
          borderRadius: 1,
          boxShadow: 2,
        },
      }}
    >
      پرش به محتوا
    </Box>
  );
}
