"use client";

import { useState } from "react";
import Box from "@mui/material/Box";
import Card from "@mui/material/Card";
import CardContent from "@mui/material/CardContent";
import Chip from "@mui/material/Chip";
import CircularProgress from "@mui/material/CircularProgress";
import Alert from "@mui/material/Alert";
import Typography from "@mui/material/Typography";
import { useToast } from "@/lib/toast-provider";
import AvatarUpload from "../components/AvatarUpload";
import { useUploadAvatar } from "../hooks/use-avatar-mutation";
import { useProfile } from "../hooks/use-profile";
import { getUserErrorMessage } from "../lib/user-errors";

function displayName(name?: string, username?: string): string {
  return name?.trim() || username?.trim() || "کاربر بنجی";
}

/**
 * View of the signed-in user's profile. General profile editing lives
 * elsewhere; the profile picture can be uploaded/replaced here through the
 * backend avatar endpoint (`POST /api/users/profile/me/avatar`), which persists
 * the new picture on the user row itself.
 */
export default function ProfilePage() {
  const { data: profile, isLoading, isError } = useProfile();
  const uploadAvatar = useUploadAvatar();
  const { showToast } = useToast();
  const [uploadError, setUploadError] = useState<string | null>(null);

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

  const handleUpload = async (file: File): Promise<boolean> => {
    setUploadError(null);
    try {
      await uploadAvatar.mutateAsync(file);
      showToast("تصویر پروفایل با موفقیت به‌روزرسانی شد.", "success");
      return true;
    } catch (error) {
      setUploadError(getUserErrorMessage(error));
      return false;
    }
  };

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
          <Box
            sx={{
              display: "flex",
              alignItems: "flex-start",
              gap: 3,
              flexWrap: "wrap",
              mb: 3,
            }}
          >
            <Box sx={{ flex: "1 1 320px", maxWidth: 420 }}>
              <AvatarUpload
                currentAvatarUrl={profile.avatarUrl}
                displayName={name}
                isUploading={uploadAvatar.isPending}
                uploadError={uploadError}
                onUpload={handleUpload}
                onFileSelected={() => setUploadError(null)}
              />
            </Box>
            <Box sx={{ minWidth: 160 }}>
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