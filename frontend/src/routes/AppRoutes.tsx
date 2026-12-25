import {
    BrowserRouter,
    Navigate,
    Route,
    Routes,
} from 'react-router'

import { AuthProvider } from '../features/auth/AuthContext'

import AuthLayout from '../layouts/AuthLayout'
import DashboardLayout from '../layouts/DashboardLayout'

import LoginPage from '../features/auth/LoginPage'
import DashboardPage from '../features/dashboard/DashboardPage'
import UserManagementPage from '../features/users/UserManagementPage'
import TeamManagementPage from '../features/teams/TeamManagementPage'
import ExerciseManagementPage from '../features/exercises/ExerciseManagementPage'
import ExerciseDetailPage from '../features/exercises/ExerciseDetailPage'
import SshInteractiveSessionPage from '../features/ssh-interactive/pages/SshInteractiveSessionPage'
import AssessmentManagementPage from '../features/assessments/AssessmentManagementPage'
import AssessmentDetailPage from '../features/assessments/AssessmentDetailPage'
import LabWorkflowPage from '../features/lab-workflow/LabWorkflowPage'
import StudentSshLabPage from '../features/lab-workflow/StudentSshLabPage'
import { SshWorkspace } from '../features/lab-workflow/SshPracticePage'
import StudentLabsPage from '../features/lab-workflow/StudentLabsPage'

import {
    WebWorkspace,
} from '../features/lab-workflow/WebPracticePage'

import PracticeLabsPage from '../features/practice-labs/PracticeLabsPage'
import PracticeLabCatalogPage from '../features/practice-labs/PracticeLabCatalogPage'
import PracticeLabDetailPage from '../features/practice-labs/PracticeLabDetailPage'

// XSS - TechStore Challenge
import XssPracticePage from '../features/practice-labs/xss/XssPracticePage'

// NetWatch - Network Traffic Analysis
import NetWatchPage from '../features/practice-labs/netwatch/NetWatchPage'

// RootQuest - Linux Security
import RootQuestPage from '../features/practice-labs/rootquest/RootQuestPage'

// EduVault - Academic Database Security
import EduVaultPage from '../features/practice-labs/eduvault/EduVaultPage'

// WinWall - Windows Firewall Challenge
import WinWallPage from '../features/practice-labs/winwall/WinWallPage'

// AESVault - The Encrypted Secret
import AESVaultPage from '../features/practice-labs/aesvault/AESVaultPage'

// TLSVault - The Broken Handshake
import TLSVaultPage from '../features/practice-labs/tlsvault/TLSVaultPage'

// OSIVault - The Last Signal
import OSIVaultPage from '../features/practice-labs/osivault/OSIVaultPage'

import ProtectedRoute from './ProtectedRoute'
import RedTeamPage from '../features/red-team/RedTeamPage'
import BlueTeamPage from '../features/blue-team/BlueTeamPage'
import WhiteTeamPage from '../features/white-team/WhiteTeamPage'

function AppRoutes() {
    return (
        <AuthProvider>
            <BrowserRouter>
                <Routes>
                    {/* Public routes */}
                    <Route element={<AuthLayout />}>
                        <Route
                            path="/login"
                            element={<LoginPage />}
                        />
                    </Route>

                    {/* Routes requiring authentication */}
                    <Route element={<ProtectedRoute />}>
                        <Route element={<DashboardLayout />}>

                            {/* Dashboard */}
                            <Route
                                path="/dashboard"
                                element={<DashboardPage />}
                            />

                            {/* User management */}
                            <Route
                                path="/users"
                                element={<UserManagementPage />}
                            />

                            {/* Team management */}
                            <Route
                                path="/teams"
                                element={<TeamManagementPage />}
                            />

                            {/* Exercise management */}
                            <Route
                                path="/exercises"
                                element={<ExerciseManagementPage />}
                            />

                            <Route
                                path="/exercises/:id"
                                element={<ExerciseDetailPage />}
                            />

                            {/* SSH Interactive Session */}
                            <Route
                                element={
                                    <ProtectedRoute
                                        allowedRoles={[
                                            'ADMIN',
                                            'INSTRUCTOR',
                                            'STUDENT',
                                        ]}
                                    />
                                }
                            >
                                <Route
                                    path="/ssh-interactive/sessions/:sessionId"
                                    element={<SshInteractiveSessionPage />}
                                />
                            </Route>

                            {/* ADMIN / INSTRUCTOR routes */}
                            <Route
                                element={
                                    <ProtectedRoute
                                        allowedRoles={[
                                            'ADMIN',
                                            'INSTRUCTOR',
                                        ]}
                                    />
                                }
                            >
                                <Route
                                    path="/lab-workflow"
                                    element={<LabWorkflowPage />}
                                />
                                <Route
                                    path="/white-team"
                                    element={<WhiteTeamPage />}
                                />
                            </Route>

                            {/* STUDENT routes */}
                            <Route
                                element={
                                    <ProtectedRoute
                                        allowedRoles={['STUDENT']}
                                    />
                                }
                            >
                                <Route
                                    path="/red-team"
                                    element={<RedTeamPage />}
                                />
                                <Route
                                    path="/blue-team"
                                    element={<BlueTeamPage />}
                                />
                                {/* Assigned exercise labs */}
                                <Route
                                    path="/my-labs"
                                    element={<StudentLabsPage />}
                                />

                                <Route
                                    path="/my-labs/ssh/:id"
                                    element={<SshWorkspace />}
                                />

                                {/* SSH exercise workspace */}
                                <Route
                                    path="/assessments/:id/ssh-lab"
                                    element={<StudentSshLabPage />}
                                />

                                {/* Independent Practice Labs */}
                                <Route
                                    path="/practice-labs"
                                    element={<PracticeLabsPage />}
                                />

                                {/* Practice Lab Catalog */}
                                <Route
                                    path="/practice-labs/categories/:slug"
                                    element={<PracticeLabCatalogPage />}
                                />

                                {/* Practice Lab Details */}
                                <Route
                                    path="/practice-labs/labs/:slug"
                                    element={<PracticeLabDetailPage />}
                                />

                                {/* XSS - TechStore Challenge */}
                                <Route
                                    path="/practice-labs/web-security/xss"
                                    element={<XssPracticePage />}
                                />

                                {/* NetWatch - Network Traffic Analysis */}
                                <Route
                                    path="/practice-labs/network-security/netwatch"
                                    element={<NetWatchPage />}
                                />

                                {/* RootQuest - Linux Security */}
                                <Route
                                    path="/practice-labs/linux-security/rootquest"
                                    element={<RootQuestPage />}
                                />

                                {/* EduVault - Academic Database Security */}
                                <Route
                                    path="/practice-labs/database-security/eduvault"
                                    element={<EduVaultPage />}
                                />

                                {/* WinWall - Windows Firewall Challenge */}
                                <Route
                                    path="/practice-labs/windows-security/winwall"
                                    element={<WinWallPage />}
                                />

                                {/* AESVault - The Encrypted Secret */}
                                <Route
                                    path="/practice-labs/cryptography/aesvault"
                                    element={<AESVaultPage />}
                                />

                                {/* TLSVault - The Broken Handshake */}
                                <Route
                                    path="/practice-labs/cryptography/tlsvault"
                                    element={<TLSVaultPage />}
                                />

                                {/* OSIVault - The Last Signal */}
                                <Route
                                    path="/practice-labs/security-fundamentals/osivault"
                                    element={<OSIVaultPage />}
                                />

                            </Route>

                            {/* Web exercise workspace */}
                            <Route
                                path="/web-practice/:id"
                                element={<WebWorkspace />}
                            />

                            {/* Assessment routes */}
                            <Route
                                path="/assessments"
                                element={<AssessmentManagementPage />}
                            />

                            <Route
                                path="/assessments/:id"
                                element={<AssessmentDetailPage />}
                            />
                        </Route>
                    </Route>

                    {/* Root route */}
                    <Route
                        path="/"
                        element={<Navigate to="/dashboard" replace />}
                    />

                    {/* Fallback route */}
                    <Route
                        path="*"
                        element={<Navigate to="/" replace />}
                    />
                </Routes>
            </BrowserRouter>
        </AuthProvider>
    )
}

export default AppRoutes
