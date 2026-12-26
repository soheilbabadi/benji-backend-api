import Image from "next/image";
import Box from "@mui/material/Box";
import AppLink from "@/components/Link";
import { ROUTES } from "@/config/navigation";

interface NavbarLogoProps {
  size?: number;
}

export default function NavbarLogo({ size = 40 }: NavbarLogoProps) {
  return (
    <Box
      component={AppLink}
      href={ROUTES.home}
      aria-label="بنجی — صفحه اصلی"
      sx={{
        display: "inline-flex",
        alignItems: "center",
        flexShrink: 0,
        borderRadius: 1,
      }}
    >
      <Image
        src="/logo.svg"
        alt="بنجی"
        width={size}
        height={size}
        loading="eager"
        style={{ display: "block" }}
      />
    </Box>
  );
}
