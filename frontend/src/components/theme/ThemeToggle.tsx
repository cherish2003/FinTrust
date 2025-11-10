import { Moon, Sun } from 'lucide-react'
import { useTheme } from './ThemeProvider'
import { Button } from '../ui/button'

export function ThemeToggle() {
  const { theme, toggle } = useTheme()
  return (
    <Button size="icon" variant="ghost" aria-label="Toggle theme" onClick={toggle}>
      {theme === 'light' ? <Moon className="w-4 h-4" /> : <Sun className="w-4 h-4" />}
    </Button>
  )
}
