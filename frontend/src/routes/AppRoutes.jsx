import { Routes, Route, Navigate } from "react-router-dom";

import Login from "../pages/Login";
import Dashboard from "../pages/Dashboard";
import ManageUnits from "../pages/ManageUnits";

import ResidentDashboard from "../modules/residents/ResidentDashboard";

import ManagerRegister from "../modules/property/ManagerRegister";
import ResidentRegister from "../modules/residents/ResidentRegister";

import ProtectedRoute from "./ProtectedRoute";


function AppRoutes() {

    return (

        <Routes>

            <Route
                path="/login"
                element={<Login />}
            />

            <Route
                path="/register/manager"
                element={<ManagerRegister />}
            />

            <Route
                path="/register/resident"
                element={<ResidentRegister />}
            />

            {/* Manager Dashboard */}

            <Route
                path="/dashboard"
                element={
                    <ProtectedRoute allowedRoles={["PROPERTY_MANAGER"]}>
                        <Dashboard />
                    </ProtectedRoute>
                }
            />

            {/* Manager Unit Management */}

            <Route
                path="/manager/units"
                element={
                    <ProtectedRoute allowedRoles={["PROPERTY_MANAGER"]}>
                        <ManageUnits />
                    </ProtectedRoute>
                }
            />

            {/* Resident Dashboard */}

            <Route
                path="/resident/dashboard"
                element={
                    <ProtectedRoute allowedRoles={["RESIDENT"]}>
                        <ResidentDashboard />
                    </ProtectedRoute>
                }
            />

            <Route
                path="/"
                element={<Navigate to="/login" replace />}
            />

            <Route
                path="*"
                element={<Navigate to="/login" replace />}
            />

        </Routes>

    );

}


export default AppRoutes;