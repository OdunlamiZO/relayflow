"use client";

// Docs: docs/codebase-components.md#marketing-components
import Link from "next/link";
import { usePathname } from "next/navigation";
import { useEffect, useState } from "react";

const GITHUB_REPOSITORY_URL = "https://github.com/OdunlamiZO/relayflow";

const NAVIGATION_LINKS = [
  { href: "/docs/public-api", label: "API" },
  { href: "/docs/self-hosting", label: "Docs" },
  { href: "/changelog", label: "Changelog" },
];

type Props = {
  wide?: boolean;
};

function GitHubMark({ className }: { className: string }) {
  return (
    <svg viewBox="0 0 16 16" className={className} aria-hidden="true">
      <path
        fill="currentColor"
        d="M8 0C3.58 0 0 3.58 0 8c0 3.54 2.29 6.53 5.47 7.59.4.07.55-.17.55-.38 0-.19-.01-.82-.01-1.49-2.01.37-2.53-.49-2.69-.94-.09-.23-.48-.94-.82-1.13-.28-.15-.68-.52-.01-.53.63-.01 1.08.58 1.23.82.72 1.21 1.87.87 2.33.66.07-.52.28-.87.51-1.07-1.78-.2-3.64-.89-3.64-3.95 0-.87.31-1.59.82-2.15-.08-.2-.36-1.02.08-2.12 0 0 .67-.21 2.2.82.64-.18 1.32-.27 2-.27.68 0 1.36.09 2 .27 1.53-1.04 2.2-.82 2.2-.82.44 1.1.16 1.92.08 2.12.51.56.82 1.27.82 2.15 0 3.07-1.87 3.75-3.65 3.95.29.25.54.73.54 1.48 0 1.07-.01 1.93-.01 2.2 0 .21.15.46.55.38A8.013 8.013 0 0016 8c0-4.42-3.58-8-8-8z"
      />
    </svg>
  );
}

export function SiteHeader({ wide = false }: Props) {
  const pathname = usePathname();
  const [menuOpen, setMenuOpen] = useState(false);

  useEffect(() => {
    if (!menuOpen) {
      return;
    }

    function handleKeyDown(event: KeyboardEvent) {
      if (event.key === "Escape") {
        setMenuOpen(false);
      }
    }

    window.addEventListener("keydown", handleKeyDown);

    return () => window.removeEventListener("keydown", handleKeyDown);
  }, [menuOpen]);

  function isActive(href: string) {
    return pathname?.replace(/\/$/, "") === href;
  }

  return (
    <header className="sticky top-0 z-30 border-b border-neutral-300 bg-neutral-100/90 backdrop-blur-md">
      <div
        className={`mx-auto flex h-16 items-center justify-between gap-6 px-6 sm:px-8 ${wide ? "max-w-7xl" : "max-w-6xl"}`}
      >
        <Link
          href="/"
          className="flex items-center gap-2 text-[15px] font-bold tracking-tight text-primary"
          onClick={() => setMenuOpen(false)}
        >
          <span className="flex h-8 w-8 items-center justify-center rounded-lg bg-secondary text-neutral-100 shadow-sm">
            <span
              className="material-symbols-rounded text-[18px]"
              aria-hidden="true"
            >
              account_tree
            </span>
          </span>
          RelayFlow
        </Link>

        <nav
          aria-label="Main"
          className="hidden items-center gap-1 rounded-full border border-neutral-300 bg-neutral-100/80 p-1 md:flex"
        >
          {NAVIGATION_LINKS.map((link) => (
            <Link
              key={link.href}
              href={link.href}
              aria-current={isActive(link.href) ? "page" : undefined}
              className={`rounded-full px-3.5 py-1.5 text-sm font-semibold transition-colors ${
                isActive(link.href)
                  ? "bg-blue-bg text-blue-text"
                  : "text-neutral-600 hover:bg-neutral-200 hover:text-primary"
              }`}
            >
              {link.label}
            </Link>
          ))}
        </nav>

        <div className="hidden items-center gap-3 md:flex">
          <Link
            href={GITHUB_REPOSITORY_URL}
            target="_blank"
            rel="noopener noreferrer"
            aria-label="RelayFlow on GitHub"
            className="flex h-9 w-9 items-center justify-center rounded-lg text-neutral-600 transition-colors hover:bg-neutral-200 hover:text-primary"
          >
            <GitHubMark className="h-[18px] w-[18px]" />
          </Link>

          <Link
            href="/docs/self-hosting"
            className="inline-flex items-center gap-1.5 rounded-lg bg-secondary px-3.5 py-2 text-sm font-semibold text-neutral-100 shadow-sm transition-colors hover:bg-secondary-dark"
          >
            Get started
            <span
              className="material-symbols-rounded text-[15px]"
              aria-hidden="true"
            >
              arrow_forward
            </span>
          </Link>
        </div>

        <button
          type="button"
          aria-label={menuOpen ? "Close menu" : "Open menu"}
          aria-expanded={menuOpen}
          aria-controls="site-menu"
          onClick={() => setMenuOpen((previous) => !previous)}
          className="flex h-10 w-10 items-center justify-center rounded-lg border border-neutral-300 text-primary transition-colors hover:bg-neutral-200 md:hidden"
        >
          <span
            className="material-symbols-rounded text-[22px]"
            aria-hidden="true"
          >
            {menuOpen ? "close" : "menu"}
          </span>
        </button>
      </div>

      {menuOpen && (
        <div
          id="site-menu"
          className="border-t border-neutral-300 bg-neutral-100 md:hidden"
        >
          <nav
            aria-label="Main"
            className="mx-auto flex max-w-6xl flex-col gap-1 px-4 py-4"
          >
            {NAVIGATION_LINKS.map((link) => (
              <Link
                key={link.href}
                href={link.href}
                aria-current={isActive(link.href) ? "page" : undefined}
                onClick={() => setMenuOpen(false)}
                className={`flex items-center justify-between rounded-lg px-3 py-3 text-base font-semibold transition-colors ${
                  isActive(link.href)
                    ? "bg-blue-bg text-blue-text"
                    : "text-neutral-700 hover:bg-neutral-200"
                }`}
              >
                {link.label}
                <span
                  className="material-symbols-rounded text-[18px] text-neutral-400"
                  aria-hidden="true"
                >
                  chevron_right
                </span>
              </Link>
            ))}

            <Link
              href={GITHUB_REPOSITORY_URL}
              target="_blank"
              rel="noopener noreferrer"
              onClick={() => setMenuOpen(false)}
              className="flex items-center gap-2 rounded-lg px-3 py-3 text-base font-semibold text-neutral-700 transition-colors hover:bg-neutral-200"
            >
              <GitHubMark className="h-[18px] w-[18px]" />
              GitHub
            </Link>

            <Link
              href="/docs/self-hosting"
              onClick={() => setMenuOpen(false)}
              className="mt-2 inline-flex items-center justify-center gap-1.5 rounded-lg bg-secondary px-4 py-3 text-base font-semibold text-neutral-100 transition-colors hover:bg-secondary-dark"
            >
              Get started
              <span
                className="material-symbols-rounded text-[17px]"
                aria-hidden="true"
              >
                arrow_forward
              </span>
            </Link>
          </nav>
        </div>
      )}
    </header>
  );
}
