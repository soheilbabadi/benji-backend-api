import Box from "@mui/material/Box";
import Typography from "@mui/material/Typography";
import Grid from "@mui/material/Grid";
import Divider from "@mui/material/Divider";
import Link from "@mui/material/Link";
import EmailOutlinedIcon from "@mui/icons-material/EmailOutlined";
import PhoneOutlinedIcon from "@mui/icons-material/PhoneOutlined";
import PlaceOutlinedIcon from "@mui/icons-material/PlaceOutlined";
import Image from "next/image";
import AppLink from "@/components/Link";
import { FOOTER_NAV_ITEMS } from "@/config/navigation";

const CONTACT_INFO = [
  { icon: <EmailOutlinedIcon fontSize="small" />, label: "ایمیل", value: "barzigan.co@gmail.com", href: "mailto:barzigan.co@gmail.com" },
  { icon: <PhoneOutlinedIcon fontSize="small" />, label: "تلفن", value: "۰۹۰۳۱۳۷۸۱۰۳", href: "tel:+989031378103" },
  { icon: <PlaceOutlinedIcon fontSize="small" />, label: "نشانی", value: "تهران، خیابان شهید رحیمی-کوچه سیار" },
];

export default function AppFooter() {
  return (
    <Box
      component="footer"
      role="contentinfo"
      sx={{
        borderTop: "1px solid",
        borderColor: "divider",
        bgcolor: "background.paper",
        mt: "auto",
      }}
    >
      <Box sx={{ maxWidth: 1200, mx: "auto", px: { xs: 2, sm: 3 }, py: 4 }}>
        <Grid container spacing={4}>
          <Grid size={{ xs: 12, md: 5 }}>
            <Box sx={{ display: "flex", alignItems: "center", gap: 1, mb: 1.5 }}>
              <Image
                src="/logo.svg"
                alt="بنجی"
                width={32}
                height={32}
                style={{ display: "block" }}
              />
              <Typography variant="h6" sx={{ fontWeight: 700 }}>
                بنجی
              </Typography>
            </Box>
            <Typography variant="body2" color="text.secondary">
              بنجی شبکه‌ای اجتماعی برای دوستداران حیوانات خانگی است؛ جایی که می‌توانید
              حیوانات گمشده را پیدا کنید، برای حیوان خود مشاوره بگیرید و با جامعه‌ای
              از علاقه‌مندان در ارتباط باشید.
            </Typography>
          </Grid>

          <Grid size={{ xs: 12, sm: 6, md: 3 }}>
            <Typography variant="subtitle2" sx={{ fontWeight: 700, mb: 1.5 }}>
              دسترسی سریع
            </Typography>
            <Box component="nav" aria-label="دسترسی سریع" sx={{ display: "flex", flexDirection: "column", gap: 0.75 }}>
              {FOOTER_NAV_ITEMS.map((item) => (
                <Link
                  key={item.href}
                  component={AppLink}
                  href={item.href}
                  color="text.secondary"
                  underline="hover"
                  sx={{ fontSize: "0.875rem", width: "fit-content" }}
                >
                  {item.label}
                </Link>
              ))}
            </Box>
          </Grid>

          <Grid size={{ xs: 12, sm: 6, md: 4 }}>
            <Typography variant="subtitle2" sx={{ fontWeight: 700, mb: 1.5 }}>
              ارتباط با ما
            </Typography>
            <Box sx={{ display: "flex", flexDirection: "column", gap: 1 }}>
              {CONTACT_INFO.map((item) => (
                <Box key={item.label} sx={{ display: "flex", alignItems: "center", gap: 1 }}>
                  <Box sx={{ color: "text.secondary", display: "flex" }}>{item.icon}</Box>
                  {item.href ? (
                    <Link component={AppLink} href={item.href} color="text.secondary" underline="hover" sx={{ fontSize: "0.875rem" }}>
                      {item.value}
                    </Link>
                  ) : (
                    <Typography variant="body2" color="text.secondary">
                      {item.value}
                    </Typography>
                  )}
                </Box>
              ))}
            </Box>
          </Grid>
        </Grid>

        <Divider sx={{ my: 3 }} />

        <Typography variant="caption" color="text.secondary" sx={{ display: "block", textAlign: "center" }}>
          © ۱۴۰۴ بنجی. تمامی حقوق محفوظ است.
        </Typography>
      </Box>
    </Box>
  );
}