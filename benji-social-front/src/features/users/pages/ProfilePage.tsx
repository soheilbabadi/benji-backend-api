"use client";

import Box from "@mui/material/Box";
import Card from "@mui/material/Card";
import CardContent from "@mui/material/CardContent";
import Chip from "@mui/material/Chip";
import CircularProgress from "@mui/material/CircularProgress";
import Alert from "@mui/material/Alert";
import Avatar from "@mui/material/Avatar";
import Typography from "@mui/material/Typography";
import { useProfile } from "../hooks/use-profile";

function displayName(name?: string, username?: string): string {
  return name?.trim() || username?.trim() || "کاربر بنجی";
}

/**
 * Read-only view of the signed-in user's profile. Editing lives elsewhere; this
 * page only presents what `GET /api/users/profile/me` returns.
 */
export default function ProfilePage() {
  const { data: profile, isLoading, isError } = useProfile();

  if (isLoading) {
    return (
      <Box sx={{ display: "flex", justifyContent: "center", py: 8 }}>
        <CircularProgress aria-label="در حال بارگذاری پروفایل" />
      </Box>
    );
  }

  if (isError || !profile) {
    return <Alert severity="error">خطا در دریافت اطلاعات پروفایل.</Alert>;
  }

  const name = displayName(profile.name, profile.username);

  const rows: Array<{ label: string; value?: string }> = [
    { label: "نام", value: profile.name },
    { label: "نام کاربری", value: profile.username },
    { label: "ایمیل", value: profile.email },
    { label: "شهر", value: profile.city },
    { label: "کشور", value: profile.country },
    { label: "وب‌سایت", value: profile.website },
  ];

  return (
    <Box>
      <Typography variant="h4" component="h1" sx={{ fontWeight: 700, mb: 3 }}>
        پروفایل من
      </Typography>

      <Card elevation={0} sx={{ border: "1px solid", borderColor: "divider", borderRadius: 2 }}>
        <CardContent sx={{ p: 3 }}>
          <Box sx={{ display: "flex", alignItems: "center", gap: 2, mb: 3 }}>
            <Avatar src={profile.avatarUrl} alt={name} sx={{ width: 64, height: 64 }}>
              {name.slice(0, 1)}
            </Avatar>
            <Box>
              <Typography variant="h6" sx={{ fontWeight: 700 }}>
                {name}
              </Typography>
              {profile.username ? (
                <Typography variant="body2" color="text.secondary">
                  @{profile.username}
                </Typography>
              ) : null}
            </Box>
          </Box>

          {profile.bio ? (
            <Typography variant="body2" color="text.secondary" sx={{ mb: 3, whiteSpace: "pre-wrap" }}>
              {profile.bio}
            </Typography>
          ) : null}

          <Box sx={{ display: "flex", flexDirection: "column", gap: 1.5 }}>
            {rows.map(({ label, value }) =>
              value ? (
                <Box key={label} sx={{ display: "flex", gap: 1, flexWrap: "wrap" }}>
                  <Chip label={label} size="small" variant="outlined" />
                  <Typography variant="body2">{value}</Typography>
                </Box>
              ) : null,
            )}
          </Box>
        </CardContent>
      </Card>
    </Box>
  );
}