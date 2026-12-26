"use client";

import Link, { type LinkProps } from "next/link";
import type { ReactNode } from "react";

export type AppLinkProps = LinkProps & {
  children?: ReactNode;
  className?: string;
};

export default function AppLink(props: AppLinkProps) {
  return <Link {...props} />;
}
